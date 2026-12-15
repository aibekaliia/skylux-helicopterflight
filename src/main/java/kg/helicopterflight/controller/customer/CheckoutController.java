package kg.helicopterflight.controller.customer;

import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.config.SessionKeys;
import kg.helicopterflight.dto.CheckoutForm;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.model.Booking;
import kg.helicopterflight.model.TourDeparture;
import kg.helicopterflight.payment.PaymentRequest;
import kg.helicopterflight.service.BookingService;
import kg.helicopterflight.service.HelicopterService;
import kg.helicopterflight.service.TourService;
import kg.helicopterflight.service.UserService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Checkout: choose passengers, pay with a card (demo payment) and get the booking. Login is required. */
@Controller
public class CheckoutController {

    private final BookingService bookingService;
    private final TourService tourService;
    private final HelicopterService helicopterService;
    private final UserService userService;

    public CheckoutController(BookingService bookingService,
                              TourService tourService,
                              HelicopterService helicopterService,
                              UserService userService) {
        this.bookingService = bookingService;
        this.tourService = tourService;
        this.helicopterService = helicopterService;
        this.userService = userService;
    }

    // ---------- Tour ----------

    @GetMapping("/checkout/tour/{departureId}")
    public String tourForm(@PathVariable Long departureId, Model model) {
        fillTourPage(model, departureId, new CheckoutForm());
        return "checkout-tour";
    }

    @PostMapping("/checkout/tour/{departureId}")
    public String tourPay(@PathVariable Long departureId,
                          @ModelAttribute("form") CheckoutForm form,
                          BindingResult bindingResult,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please check the numbers you entered.");
            fillTourPage(model, departureId, form);
            return "checkout-tour";
        }
        try {
            Booking booking = bookingService.bookTour(currentUser(session), departureId,
                    form.getAdults(), form.getChildren(), toPayment(form));
            redirectAttributes.addFlashAttribute("successKey", "checkout.success");
            return "redirect:/account/bookings/" + booking.getId();
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            fillTourPage(model, departureId, form);
            return "checkout-tour";
        }
    }

    // ---------- Rent ----------

    @GetMapping("/checkout/rent/{helicopterId}")
    public String rentForm(@PathVariable Long helicopterId, Model model) {
        fillRentPage(model, helicopterId, new CheckoutForm());
        return "checkout-rent";
    }

    @PostMapping("/checkout/rent/{helicopterId}")
    public String rentPay(@PathVariable Long helicopterId,
                          @ModelAttribute("form") CheckoutForm form,
                          BindingResult bindingResult,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please check the date, time and numbers you entered.");
            fillRentPage(model, helicopterId, form);
            return "checkout-rent";
        }
        try {
            Booking booking = bookingService.bookRent(currentUser(session), helicopterId,
                    form.getStartTime(), form.getHours(), form.getPassengers(), toPayment(form));
            redirectAttributes.addFlashAttribute("successKey", "checkout.success");
            return "redirect:/account/bookings/" + booking.getId();
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            fillRentPage(model, helicopterId, form);
            return "checkout-rent";
        }
    }

    // ---------- helpers ----------

    private void fillTourPage(Model model, Long departureId, CheckoutForm form) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        TourDeparture departure = tourService.getDeparture(departureId);
        model.addAttribute("form", form);
        model.addAttribute("departure", departure);
        model.addAttribute("tour", tourService.get(departure.getTourId(), lang));
    }

    private void fillRentPage(Model model, Long helicopterId, CheckoutForm form) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        model.addAttribute("form", form);
        model.addAttribute("helicopter", helicopterService.get(helicopterId, lang));
    }

    private AppUser currentUser(HttpSession session) {
        return userService.get((Long) session.getAttribute(SessionKeys.USER_ID));
    }

    private PaymentRequest toPayment(CheckoutForm form) {
        PaymentRequest payment = new PaymentRequest();
        payment.setCardNumber(form.getCardNumber());
        payment.setExpiry(form.getExpiry());
        payment.setCvv(form.getCvv());
        payment.setHolderName(form.getHolderName());
        return payment;
    }
}
