package kg.helicopterflight.payment;

/**
 * A payment provider. Today we use MockPaymentGateway (a demo).
 * A real provider (Stripe, a local bank...) would be another class that implements this interface.
 */
public interface PaymentGateway {

    /** Charges the card or throws PaymentException. */
    PaymentResult charge(PaymentRequest request);
}
