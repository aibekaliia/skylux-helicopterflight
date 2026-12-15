package kg.helicopterflight.model;

import java.math.BigDecimal;

public class Helicopter extends Vehicle {

    private int seats;
    private int rangeKm;
    private int cruiseSpeedKmh;
    private boolean forRent = true;
    private boolean forSale;
    private BigDecimal rentPricePerHour;
    private BigDecimal salePrice;
    private boolean available = true;
    private String imageUrl;

    @Override
    public String getTypeName() {
        return "Helicopter";
    }

    public String getDescription() { return text("description"); }

    public String getImage() {
        return (imageUrl == null || imageUrl.isBlank()) ? "/images/placeholder-helicopter.svg" : imageUrl;
    }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public int getRangeKm() { return rangeKm; }
    public void setRangeKm(int rangeKm) { this.rangeKm = rangeKm; }
    public int getCruiseSpeedKmh() { return cruiseSpeedKmh; }
    public void setCruiseSpeedKmh(int cruiseSpeedKmh) { this.cruiseSpeedKmh = cruiseSpeedKmh; }
    public boolean isForRent() { return forRent; }
    public void setForRent(boolean forRent) { this.forRent = forRent; }
    public boolean isForSale() { return forSale; }
    public void setForSale(boolean forSale) { this.forSale = forSale; }
    public BigDecimal getRentPricePerHour() { return rentPricePerHour; }
    public void setRentPricePerHour(BigDecimal rentPricePerHour) { this.rentPricePerHour = rentPricePerHour; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
