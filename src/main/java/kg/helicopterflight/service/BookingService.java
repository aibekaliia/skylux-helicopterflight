package kg.helicopterflight.service;

import kg.helicopterflight.exception.BookingConflictException;
import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.exception.ValidationException;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.model.Booking;
import kg.helicopterflight.model.BookingStatus;
import kg.helicopterflight.model.BookingType;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.model.Tour;
import kg.helicopterflight.model.TourDeparture;
import kg.helicopterflight.payment.PaymentGateway;
import kg.helicopterflight.payment.PaymentRequest;
import kg.helicopterflight.payment.PaymentResult;
import kg.helicopterflight.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Booking rules: seats, free time, price, payment, cancellation. */
@Service
public class BookingService {

    private static final int FREE_CANCELLATION_HOURS = 48;

    private final BookingRepository bookingRepository;
    private final TourService tourService;
    private final HelicopterService helicopterService;
    private final UserService userService;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingRepository bookingRepository,
                          TourService tourService,
                          HelicopterService helicopterService,
                          UserService userService,
                          PaymentGateway paymentGateway) {
        this.bookingRepository = bookingRepository;
        this.tourService = tourService;
        this.helicopterService = helicopterService;
        this.userService = userService;
        this.paymentGateway = paymentGateway;
    }

    /** Books places on a tour departure and charges the card. */
    @Transactional
    public Booking bookTour(AppUser user, Long departureId, int adults, int children, PaymentRequest card) {
        if (adults < 1) {
            throw new ValidationException("At least one adult is required.");
        }
        if (children < 0 || children > 10) {
            throw new ValidationException("The number of children is not valid.");
        }
        TourDeparture departure = tourService.getDeparture(departureId);
        if (!departure.getStartDate().isAfter(LocalDate.now())) {
            throw new BookingConflictException("This departure is already in the past.");
        }
        int passengers = adults + children;
        if (passengers > departure.getSeatsLeft()) {
            throw new BookingConflictException("Only " + departure.getSeatsLeft() + " seats are left for this date.");
        }
        Tour tour = tourService.get(departure.getTourId(), "en");
        if (!tour.isActive()) {
            throw new BookingConflictException("This tour is not available now.");
        }
        BigDecimal total = tour.calculatePrice(adults, children);

        card.setAmount(total);
        PaymentResult payment = paymentGateway.charge(card);

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setType(BookingType.TOUR);
        booking.setDepartureId(departureId);
        booking.setAdults(adults);
        booking.setChildren(children);
        booking.setTotalPrice(total);
        booking.setStatus(BookingStatus.PAID);
        booking.setPaymentReference(payment.getReference());
        booking.setCardLast4(payment.getCardLast4());
        return bookingRepository.save(booking);
    }

    /** Books a private helicopter flight for a chosen time and charges the card. */
    @Transactional
    public Booking bookRent(AppUser user, Long helicopterId, LocalDateTime start, int hours, int passengers,
                            PaymentRequest card) {
        if (start == null || !start.isAfter(LocalDateTime.now().plusHours(2))) {
            throw new ValidationException("The flight must start at least 2 hours from now.");
        }
        if (hours < 1 || hours > 12) {
            throw new ValidationException("Flight duration must be between 1 and 12 hours.");
        }
        Helicopter helicopter = helicopterService.get(helicopterId, "en");
        if (!helicopter.isForRent() || !helicopter.isAvailable()) {
            throw new BookingConflictException("This helicopter is not available for rent.");
        }
        if (passengers < 1 || passengers > helicopter.getSeats()) {
            throw new ValidationException("This helicopter has " + helicopter.getSeats() + " seats.");
        }
        LocalDateTime end = start.plusHours(hours);
        boolean busy = bookingRepository.findActiveRentByHelicopterId(helicopterId)
                .stream().anyMatch(b -> b.overlaps(start, end));
        if (busy) {
            throw new BookingConflictException("This helicopter is already booked for the selected time.");
        }
        BigDecimal total = helicopter.getRentPricePerHour().multiply(BigDecimal.valueOf(hours));

        card.setAmount(total);
        PaymentResult payment = paymentGateway.charge(card);

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setType(BookingType.RENT);
        booking.setHelicopterId(helicopterId);
        booking.setFlightStart(start);
        booking.setFlightHours(hours);
        booking.setAdults(passengers);
        booking.setChildren(0);
        booking.setTotalPrice(total);
        booking.setStatus(BookingStatus.PAID);
        booking.setPaymentReference(payment.getReference());
        booking.setCardLast4(payment.getCardLast4());
        return bookingRepository.save(booking);
    }

    public List<Booking> findByUser(Long userId, String lang) {
        List<Booking> list = bookingRepository.findByUserId(userId);
        list.forEach(b -> enrich(b, lang));
        return list;
    }

    /** All bookings for the admin, with the customer attached. */
    public List<Booking> findAll(String lang) {
        List<Booking> list = bookingRepository.findAll();
        for (Booking b : list) {
            enrich(b, lang);
            userService.find(b.getUserId()).ifPresent(b::setUser);
        }
        return list;
    }

    public Booking get(Long id, String lang) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
        enrich(booking, lang);
        return booking;
    }

    /** A customer can open only his own booking. */
    public Booking getForUser(Long id, AppUser user, String lang) {
        Booking booking = get(id, lang);
        if (!booking.getUserId().equals(user.getId())) {
            throw new ResourceNotFoundException("Booking", id);
        }
        return booking;
    }

    /** Free cancellation up to 48 hours before the trip. The refund is only simulated. */
    public void cancelByUser(AppUser user, Long bookingId) {
        Booking booking = getForUser(bookingId, user, "en");
        if (!booking.getStatus().canMoveTo(BookingStatus.CANCELLED)) {
            throw new BookingConflictException("This booking cannot be cancelled.");
        }
        LocalDateTime tripStart = booking.getType() == BookingType.RENT
                ? booking.getFlightStart() : booking.getTripDate().atStartOfDay();
        if (LocalDateTime.now().plusHours(FREE_CANCELLATION_HOURS).isAfter(tripStart)) {
            throw new BookingConflictException("Free cancellation is possible up to "
                    + FREE_CANCELLATION_HOURS + " hours before the trip. Please contact the manager.");
        }
        bookingRepository.updateStatus(bookingId, BookingStatus.CANCELLED);
    }

    /** Used by the admin: complete or cancel a paid booking. */
    public void changeStatus(Long bookingId, BookingStatus target) {
        Booking booking = get(bookingId, "en");
        if (!booking.getStatus().canMoveTo(target)) {
            throw new BookingConflictException("Booking #" + bookingId + " cannot move from "
                    + booking.getStatus() + " to " + target + ".");
        }
        bookingRepository.updateStatus(bookingId, target);
    }

    /** Adds the helicopter or tour, the trip date, a title and packing tips to a booking. */
    private void enrich(Booking booking, String lang) {
        if (booking.getType() == BookingType.TOUR) {
            TourDeparture departure = tourService.getDeparture(booking.getDepartureId());
            Tour tour = tourService.get(departure.getTourId(), lang);
            booking.setTour(tour);
            booking.setTripDate(departure.getStartDate());
            booking.setTitle(tour.getTitle());
            booking.setTips(tour.getTips());
        } else {
            Helicopter helicopter = helicopterService.get(booking.getHelicopterId(), lang);
            booking.setHelicopter(helicopter);
            booking.setTripDate(booking.getFlightStart().toLocalDate());
            booking.setTitle(helicopter.getFullName());
        }
    }
}
