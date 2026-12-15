package kg.helicopterflight.controller.customer;

import jakarta.servlet.http.HttpServletRequest;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryType;
import kg.helicopterflight.service.InquiryService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Photoshoot requests are saved as inquiries, so the admin sees them in Requests. */
@Controller
public class PhotoshootController {
    private final InquiryService inquiryService;

    public PhotoshootController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping("/photoshoots")
    public String page() {
        return "photoshoots";
    }

    @PostMapping("/photoshoots")
    public String send(@RequestParam String fullName, @RequestParam String email,
                       @RequestParam String phone, @RequestParam String preferredDates,
                       @RequestParam int adults, @RequestParam("pack") String pack,
                       @RequestParam String location, @RequestParam String photographer,
                       @RequestParam(defaultValue = "") String wishes, RedirectAttributes flash) {
        Inquiry q = new Inquiry();
        q.setType(InquiryType.PHOTOSHOOT);
        q.setFullName(fullName);
        q.setEmail(email);
        q.setPhone(phone);
        q.setPreferredDates(preferredDates);
        q.setAdults(adults);
        q.setMessage("Package: " + pack + "; location: " + location
                + "; photographer: " + photographer + "; wishes: " + wishes);
        try {
            inquiryService.create(q);
            flash.addFlashAttribute("successKey", "inquiry.sent");
        } catch (AppException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/photoshoots";
    }
}
