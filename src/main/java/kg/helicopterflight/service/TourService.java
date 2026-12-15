package kg.helicopterflight.service;

import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.exception.ValidationException;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.model.Region;
import kg.helicopterflight.model.Tour;
import kg.helicopterflight.model.TourDeparture;
import kg.helicopterflight.repository.HelicopterRepository;
import kg.helicopterflight.repository.RegionRepository;
import kg.helicopterflight.repository.TourRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TourService {

    private final TourRepository tourRepository;
    private final RegionRepository regionRepository;
    private final HelicopterRepository helicopterRepository;
    private final TranslationService translationService;

    public TourService(TourRepository tourRepository,
                       RegionRepository regionRepository,
                       HelicopterRepository helicopterRepository,
                       TranslationService translationService) {
        this.tourRepository = tourRepository;
        this.regionRepository = regionRepository;
        this.helicopterRepository = helicopterRepository;
        this.translationService = translationService;
    }

    /** Tours for the customer site: only active tours, optionally from one region. */
    public List<Tour> findActive(String lang, String regionCode) {
        List<Tour> tours = findAll(lang).stream().filter(Tour::isActive).collect(Collectors.toList());
        if (regionCode != null && !regionCode.isBlank()) {
            tours = tours.stream()
                    .filter(t -> t.getRegion() != null && regionCode.equals(t.getRegion().getCode()))
                    .collect(Collectors.toList());
        }
        for (Tour tour : tours) {
            fillDepartures(tour);
        }
        return tours;
    }

    /** All tours (the admin sees inactive ones too). */
    public List<Tour> findAll(String lang) {
        List<Tour> tours = tourRepository.findAll();
        translationService.localize(tours, TranslationService.TOUR, lang);
        List<Region> regions = regionRepository.findAll();
        translationService.localize(regions, TranslationService.REGION, lang);
        for (Tour tour : tours) {
            for (Region region : regions) {
                if (region.getId().equals(tour.getRegionId())) {
                    tour.setRegion(region);
                }
            }
        }
        return tours;
    }

    /** One tour with its region, helicopters and departures (with free seats). */
    public Tour get(Long id, String lang) {
        Tour tour = tourRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tour", id));
        translationService.localize(tour, TranslationService.TOUR, lang);
        regionRepository.findById(tour.getRegionId()).ifPresent(region -> {
            translationService.localize(region, TranslationService.REGION, lang);
            tour.setRegion(region);
        });
        List<Helicopter> helicopters = new ArrayList<>();
        for (Long helicopterId : tourRepository.findHelicopterIds(id)) {
            helicopterRepository.findById(helicopterId).ifPresent(helicopters::add);
        }
        translationService.localize(helicopters, TranslationService.HELICOPTER, lang);
        tour.setHelicopters(helicopters);
        fillDepartures(tour);
        return tour;
    }

    public TourDeparture getDeparture(Long departureId) {
        TourDeparture d = tourRepository.findDepartureById(departureId)
                .orElseThrow(() -> new ResourceNotFoundException("Departure", departureId));
        d.setSeatsLeft(d.getSeatsTotal() - (int) tourRepository.countSeatsTaken(d.getId()));
        return d;
    }

    public List<Long> getHelicopterIds(Long tourId) {
        return tourRepository.findHelicopterIds(tourId);
    }

    public Tour save(Tour tour, List<Long> helicopterIds, Map<String, String> params) {
        validate(tour);
        tourRepository.save(tour);
        tourRepository.replaceHelicopters(tour.getId(), helicopterIds == null ? new ArrayList<>() : helicopterIds);
        translationService.saveFromParams(TranslationService.TOUR, tour.getId(), params,
                List.of("title", "summary", "tips"));
        return tour;
    }

    public void delete(Long id) {
        tourRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tour", id));
        if (tourRepository.countBookingsOfTour(id) > 0) {
            throw new ValidationException("This tour has bookings and cannot be deleted. Mark it as inactive instead.");
        }
        tourRepository.deleteById(id);
        translationService.deleteAll(TranslationService.TOUR, id);
    }

    public void addDeparture(Long tourId, LocalDate date, int seats) {
        Tour tour = tourRepository.findById(tourId).orElseThrow(() -> new ResourceNotFoundException("Tour", tourId));
        if (date == null || !date.isAfter(LocalDate.now())) {
            throw new ValidationException("The departure date must be in the future.");
        }
        if (seats < 1 || seats > tour.getMaxGroupSize()) {
            throw new ValidationException("Seats must be between 1 and " + tour.getMaxGroupSize() + ".");
        }
        TourDeparture d = new TourDeparture();
        d.setTourId(tourId);
        d.setStartDate(date);
        d.setSeatsTotal(seats);
        tourRepository.saveDeparture(d);
    }

    public void deleteDeparture(Long departureId) {
        if (tourRepository.countBookingsOfDeparture(departureId) > 0) {
            throw new ValidationException("This departure has bookings and cannot be deleted.");
        }
        tourRepository.deleteDeparture(departureId);
    }

    public List<TourDeparture> departuresOf(Long tourId) {
        List<TourDeparture> list = tourRepository.findDepartures(tourId);
        for (TourDeparture d : list) {
            d.setSeatsLeft(d.getSeatsTotal() - (int) tourRepository.countSeatsTaken(d.getId()));
        }
        return list;
    }

    /** Only future departures are shown to customers. */
    private void fillDepartures(Tour tour) {
        List<TourDeparture> upcoming = departuresOf(tour.getId()).stream()
                .filter(d -> d.getStartDate().isAfter(LocalDate.now()))
                .collect(Collectors.toList());
        tour.setDepartures(upcoming);
    }

    private void validate(Tour t) {
        if (t.getRegionId() == null || regionRepository.findById(t.getRegionId()).isEmpty()) {
            throw new ValidationException("Please choose a region.");
        }
        if (t.getDurationDays() < 1 || t.getDurationDays() > 14) {
            throw new ValidationException("Duration must be between 1 and 14 days.");
        }
        if (t.getPricePerPerson() == null || t.getPricePerPerson().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Price per person must be greater than zero.");
        }
        if (t.getChildPercent() < 0 || t.getChildPercent() > 100) {
            throw new ValidationException("Child price must be between 0 and 100 percent of the adult price.");
        }
        if (t.getMaxGroupSize() < 1 || t.getMaxGroupSize() > 40) {
            throw new ValidationException("Maximum group size must be between 1 and 40.");
        }
    }
}
