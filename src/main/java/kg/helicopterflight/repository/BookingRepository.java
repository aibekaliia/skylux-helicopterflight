package kg.helicopterflight.repository;

import kg.helicopterflight.model.Booking;
import kg.helicopterflight.model.BookingStatus;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    List<Booking> findAll();
    Optional<Booking> findById(Long id);
    List<Booking> findByUserId(Long userId);
    /** Paid rent bookings of one helicopter (they block its time). */
    List<Booking> findActiveRentByHelicopterId(Long helicopterId);
    Booking save(Booking booking);
    void updateStatus(Long bookingId, BookingStatus status);
    long countByHelicopterId(Long helicopterId);
}
