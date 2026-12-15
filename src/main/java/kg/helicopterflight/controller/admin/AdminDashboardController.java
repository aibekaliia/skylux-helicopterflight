package kg.helicopterflight.controller.admin;

import kg.helicopterflight.model.Booking;
import kg.helicopterflight.model.BookingStatus;
import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryStatus;
import kg.helicopterflight.service.BookingService;
import kg.helicopterflight.service.HelicopterService;
import kg.helicopterflight.service.InquiryService;
import kg.helicopterflight.service.TourService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class AdminDashboardController {

    private final InquiryService inquiryService;
    private final BookingService bookingService;
    private final HelicopterService helicopterService;
    private final TourService tourService;

    public AdminDashboardController(InquiryService inquiryService,
                                    BookingService bookingService,
                                    HelicopterService helicopterService,
                                    TourService tourService) {
        this.inquiryService = inquiryService;
        this.bookingService = bookingService;
        this.helicopterService = helicopterService;
        this.tourService = tourService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        List<Inquiry> inquiries = inquiryService.findAll();
        List<Booking> bookings = bookingService.findAll("en");
        BigDecimal revenue = bookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("newInquiries", inquiries.stream().filter(q -> q.getStatus() == InquiryStatus.NEW).count());
        model.addAttribute("inquiryCount", inquiries.size());
        model.addAttribute("bookingCount", bookings.size());
        model.addAttribute("paidCount", bookings.stream().filter(b -> b.getStatus() == BookingStatus.PAID).count());
        model.addAttribute("revenue", revenue);
        model.addAttribute("helicopterCount", helicopterService.findAll("en").size());
        model.addAttribute("tourCount", tourService.findAll("en").size());
        return "admin/dashboard";
    }
}
