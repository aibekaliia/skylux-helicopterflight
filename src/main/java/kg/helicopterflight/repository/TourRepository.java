package kg.helicopterflight.repository;

import kg.helicopterflight.model.Tour;
import kg.helicopterflight.model.TourDeparture;

import java.util.List;
import java.util.Optional;

public interface TourRepository {
    List<Tour> findAll();
    Optional<Tour> findById(Long id);
    Tour save(Tour tour);
    void deleteById(Long id);

    List<TourDeparture> findDepartures(Long tourId);
    Optional<TourDeparture> findDepartureById(Long departureId);
    TourDeparture saveDeparture(TourDeparture departure);
    void deleteDeparture(Long departureId);

    /** N:M link table tour_helicopter. */
    List<Long> findHelicopterIds(Long tourId);
    void replaceHelicopters(Long tourId, List<Long> helicopterIds);

    /** Seats already taken by paid bookings. */
    long countSeatsTaken(Long departureId);
    long countBookingsOfTour(Long tourId);
    long countBookingsOfDeparture(Long departureId);
}
