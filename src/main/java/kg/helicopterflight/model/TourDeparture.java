package kg.helicopterflight.model;

import java.time.LocalDate;
import java.util.Objects;

/** One date when a tour starts. Has a limited number of seats. */
public class TourDeparture {

    private Long id;
    private Long tourId;
    private LocalDate startDate;
    private int seatsTotal;
    private int seatsLeft; // filled by the service

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public int getSeatsTotal() { return seatsTotal; }
    public void setSeatsTotal(int seatsTotal) { this.seatsTotal = seatsTotal; }
    public int getSeatsLeft() { return seatsLeft; }
    public void setSeatsLeft(int seatsLeft) { this.seatsLeft = seatsLeft; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TourDeparture other = (TourDeparture) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return "TourDeparture{id=" + id + ", date=" + startDate + ", left=" + seatsLeft + "}"; }
}
