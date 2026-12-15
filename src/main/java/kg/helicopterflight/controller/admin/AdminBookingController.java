package kg.helicopterflight.controller.admin;

import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.BookingStatus;
import kg.helicopterflight.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin: all paid bookings. A booking can be completed or cancelled. */
@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;

    public AdminBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bookings", bookingService.findAll("en"));
        return "admin/bookings";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return move(id, BookingStatus.COMPLETED, redirectAttributes);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return move(id, BookingStatus.CANCELLED, redirectAttributes);
    }

    private String move(Long id, BookingStatus target, RedirectAttributes redirectAttributes) {
        try {
            bookingService.changeStatus(id, target);
            redirectAttributes.addFlashAttribute("success", "Booking #" + id + " is now " + target + ".");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }
}
