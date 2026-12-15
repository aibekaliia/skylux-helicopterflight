package kg.helicopterflight.payment;

import kg.helicopterflight.exception.PaymentException;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.UUID;

/**
 * DEMO payment: no real money moves.
 * Test card: 4242 4242 4242 4242 (works). A card that ends with 0002 is declined.
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult charge(PaymentRequest request) {
        String number = request.getCardNumber() == null ? "" : request.getCardNumber().replaceAll("[\\s-]", "");
        if (!number.matches("\\d{13,19}") || !passesLuhn(number)) {
            throw new PaymentException("The card number is not valid.");
        }
        if (request.getHolderName() == null || request.getHolderName().trim().length() < 3) {
            throw new PaymentException("Please enter the name on the card.");
        }
        if (request.getCvv() == null || !request.getCvv().matches("\\d{3,4}")) {
            throw new PaymentException("The security code (CVV) is not valid.");
        }
        if (!expiryIsValid(request.getExpiry())) {
            throw new PaymentException("The card is expired or the date is not valid (use MM/YY).");
        }
        if (number.endsWith("0002")) {
            throw new PaymentException("Your bank declined the payment.");
        }
        String reference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(reference, number.substring(number.length() - 4));
    }

    /** Luhn algorithm: the standard check of card numbers. */
    private boolean passesLuhn(String number) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = number.charAt(i) - '0';
            if (doubleIt) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    private boolean expiryIsValid(String expiry) {
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return false;
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3, 5));
        return !YearMonth.of(year, month).isBefore(YearMonth.now());
    }
}
