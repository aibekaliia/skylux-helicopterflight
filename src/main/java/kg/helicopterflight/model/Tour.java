package kg.helicopterflight.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Tour extends Localized {

    private Long id;
    private Long regionId;
    private Region region;
    private int durationDays = 1;
    private BigDecimal pricePerPerson;
    private int childPercent = 70;
    private int maxGroupSize = 6;
    private boolean active = true;
    private String imageUrl;
    private List<Helicopter> helicopters = new ArrayList<>();
    private List<TourDeparture> departures = new ArrayList<>();

    public String getTitle() { return text("title"); }
    public String getSummary() { return text("summary"); }
    public String getTips() { return text("tips"); }

    /** Price of a child ticket: a percent of the adult price. */
    public BigDecimal getChildPrice() {
        return pricePerPerson.multiply(BigDecimal.valueOf(childPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /** Total price for a group (domain logic lives in the model). */
    public BigDecimal calculatePrice(int adults, int children) {
        return pricePerPerson.multiply(BigDecimal.valueOf(adults))
                .add(getChildPrice().multiply(BigDecimal.valueOf(children)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String getImage() {
        if (imageUrl != null && !imageUrl.isBlank()) return imageUrl;
        return region != null ? region.getImage() : "/images/placeholder-mountain.svg";
    }

    @Override
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }
    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public BigDecimal getPricePerPerson() { return pricePerPerson; }
    public void setPricePerPerson(BigDecimal pricePerPerson) { this.pricePerPerson = pricePerPerson; }
    public int getChildPercent() { return childPercent; }
    public void setChildPercent(int childPercent) { this.childPercent = childPercent; }
    public int getMaxGroupSize() { return maxGroupSize; }
    public void setMaxGroupSize(int maxGroupSize) { this.maxGroupSize = maxGroupSize; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public List<Helicopter> getHelicopters() { return helicopters; }
    public void setHelicopters(List<Helicopter> helicopters) { this.helicopters = helicopters; }
    public List<TourDeparture> getDepartures() { return departures; }
    public void setDepartures(List<TourDeparture> departures) { this.departures = departures; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tour other = (Tour) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return "Tour{id=" + id + ", days=" + durationDays + ", price=" + pricePerPerson + "}"; }
}
