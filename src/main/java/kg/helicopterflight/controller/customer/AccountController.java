package kg.helicopterflight.controller.customer;

import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.config.SessionKeys;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.model.Booking;
import kg.helicopterflight.service.BookingService;
import kg.helicopterflight.service.UserService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Personal account: next trip with countdown and tips, and the history of all bookings. */
@Controller
public class AccountController {

    private final BookingService bookingService;
    private final UserService userService;

    public AccountController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping("/account")
    public String account(HttpSession session, Model model) {
        AppUser user = currentUser(session);
        List<Booking> bookings = bookingService.findByUser(user.getId(), lang());
        Optional<Booking> next = bookings.stream()
                .filter(b -> b.getStatus().isActive() && b.getDaysLeft() >= 0)
                .min(Comparator.comparing(Booking::getTripDate));
        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("nextTrip", next.orElse(null));
        return "account";
    }

    @GetMapping("/account/bookings/{id}")
    public String details(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("booking", bookingService.getForUser(id, currentUser(session), lang()));
        return "booking-details";
    }

    @PostMapping("/account/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelByUser(currentUser(session), id);
            redirectAttributes.addFlashAttribute("successKey", "account.cancelled");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/account/bookings/" + id;
    }

    private AppUser currentUser(HttpSession session) {
        return userService.get((Long) session.getAttribute(SessionKeys.USER_ID));
    }

    private String lang() {
        return LocaleContextHolder.getLocale().getLanguage();
    }
}
