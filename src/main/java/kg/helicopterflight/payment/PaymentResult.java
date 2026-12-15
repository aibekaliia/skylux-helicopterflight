package kg.helicopterflight.payment;

/** What we keep after a successful payment: only a reference and the last 4 digits. */
public class PaymentResult {

    private final String reference;
    private final String cardLast4;

    public PaymentResult(String reference, String cardLast4) {
        this.reference = reference;
        this.cardLast4 = cardLast4;
    }

    public String getReference() { return reference; }
    public String getCardLast4() { return cardLast4; }
}
