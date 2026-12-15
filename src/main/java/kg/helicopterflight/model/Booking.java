package kg.helicopterflight.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {

    private Long id;
    private Long userId;
    private BookingType type;
    private Long helicopterId;
    private Long departureId;
    private LocalDateTime flightStart;
    private int flightHours;
    private int adults;
    private int children;
    private BigDecimal totalPrice;
    private BookingStatus status = BookingStatus.PAID;
    private String paymentReference;
    private String cardLast4;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Filled by the service for display (not stored in the booking table)
    private AppUser user;
    private Helicopter helicopter;
    private Tour tour;
    private LocalDate tripDate;
    private String title;
    private String tips;

    public int getPassengers() {
        return adults + children;
    }

    public LocalDateTime getEndTime() {
        return flightStart.plusHours(flightHours);
    }

    /** True if this rent booking overlaps with the time slot [start, end). */
    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        return flightStart.isBefore(end) && getEndTime().isAfter(start);
    }

    /** Days left until the trip (negative if it is already in the past). */
    public long getDaysLeft() {
        return tripDate == null ? 0 : java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), tripDate);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public BookingType getType() { return type; }
    public void setType(BookingType type) { this.type = type; }
    public Long getHelicopterId() { return helicopterId; }
    public void setHelicopterId(Long helicopterId) { this.helicopterId = helicopterId; }
    public Long getDepartureId() { return departureId; }
    public void setDepartureId(Long departureId) { this.departureId = departureId; }
    public LocalDateTime getFlightStart() { return flightStart; }
    public void setFlightStart(LocalDateTime flightStart) { this.flightStart = flightStart; }
    public int getFlightHours() { return flightHours; }
    public void setFlightHours(int flightHours) { this.flightHours = flightHours; }
    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }
    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Helicopter getHelicopter() { return helicopter; }
    public void setHelicopter(Helicopter helicopter) { this.helicopter = helicopter; }
    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }
    public LocalDate getTripDate() { return tripDate; }
    public void setTripDate(LocalDate tripDate) { this.tripDate = tripDate; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTips() { return tips; }
    public void setTips(String tips) { this.tips = tips; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking other = (Booking) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Booking{id=" + id + ", type=" + type + ", total=" + totalPrice + ", status=" + status + "}";
    }
}
