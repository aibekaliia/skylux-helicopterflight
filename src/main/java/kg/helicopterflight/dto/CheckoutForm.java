package kg.helicopterflight.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/** Data typed at checkout (tour or rent). Card data is only used for the payment and never stored. */
public class CheckoutForm {

    private int adults = 1;
    private int children;

    // rent only
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startTime;
    private int hours = 1;
    private int passengers = 1;

    // payment (never stored)
    private String cardNumber;
    private String expiry;
    private String cvv;
    private String holderName;

    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }
    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }
    public int getPassengers() { return passengers; }
    public void setPassengers(int passengers) { this.passengers = passengers; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
}
