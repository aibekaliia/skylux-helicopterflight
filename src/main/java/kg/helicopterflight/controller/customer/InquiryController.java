package kg.helicopterflight.controller.customer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.config.SessionKeys;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.service.InquiryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Requests from visitors: consultation, buy request, questions about a tour. */
@Controller
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping("/consultation")
    public String consultation() {
        return "consultation";
    }

    @PostMapping("/inquiries")
    public String create(@ModelAttribute Inquiry inquiry,
                         BindingResult bindingResult,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        String back = backUrl(inquiry);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorKey", "inquiry.invalid");
            return "redirect:" + back;
        }
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.USER_ID) instanceof Long) {
            inquiry.setUserId((Long) session.getAttribute(SessionKeys.USER_ID));
        }
        try {
            inquiryService.create(inquiry);
            redirectAttributes.addFlashAttribute("successKey", "inquiry.sent");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:" + back;
    }

    /** Where to go after sending: back to the page of the request. */
    private String backUrl(Inquiry inquiry) {
        switch (inquiry.getType()) {
            case BUY:
                return inquiry.getHelicopterId() == null ? "/buy" : "/buy/" + inquiry.getHelicopterId();
            case TOUR:
                return inquiry.getTourId() == null ? "/tours" : "/tours/" + inquiry.getTourId();
            case RENT:
                return inquiry.getHelicopterId() == null ? "/rent" : "/rent/" + inquiry.getHelicopterId();
            default:
                return "/consultation";
        }
    }
}
