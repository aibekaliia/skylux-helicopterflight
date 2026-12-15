package kg.helicopterflight.payment;

import java.math.BigDecimal;

/** Card data typed by the customer. It lives only in memory during the payment and is never saved. */
public class PaymentRequest {

    private String cardNumber;
    private String expiry;   // MM/YY
    private String cvv;
    private String holderName;
    private BigDecimal amount;

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
