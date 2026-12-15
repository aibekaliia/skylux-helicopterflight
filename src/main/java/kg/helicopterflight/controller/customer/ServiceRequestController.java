package kg.helicopterflight.controller.customer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryType;
import kg.helicopterflight.service.InquiryService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Sell Your Helicopter and Become a Partner. Requests appear in the admin Requests page. */
@Controller
public class ServiceRequestController {
    private static final Map<String, String> IMAGES = Map.of("image/jpeg", ".jpg", "image/png", ".png");
    private final InquiryService inquiryService;

    public ServiceRequestController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping("/sell")
    public String sellPage() {
        return "sell";
    }

    @GetMapping("/partner")
    public String partnerPage() {
        return "partner";
    }

    @PostMapping("/sell")
    public String sell(@RequestParam String fullName, @RequestParam String email, @RequestParam String phone,
                       @RequestParam String manufacturer, @RequestParam String model, @RequestParam int year,
                       @RequestParam int hours, @RequestParam String condition, @RequestParam long price,
                       @RequestParam(defaultValue = "") String info,
                       @RequestParam(required = false) List<MultipartFile> photos,
                       RedirectAttributes flash) throws IOException {
        List<String> saved = new ArrayList<>();
        if (photos != null) {
            Path folder = Path.of("data", "uploads");
            Files.createDirectories(folder);
            for (MultipartFile photo : photos.stream().limit(5).toList()) {
                String type = photo.getContentType();
                if (photo.isEmpty() || type == null || !IMAGES.containsKey(type)) continue;
                String name = UUID.randomUUID() + IMAGES.get(type);
                Files.write(folder.resolve(name), photo.getBytes());
                saved.add("/admin/uploads/" + name);
            }
        }
        String message = manufacturer + " " + model + ", year " + year + ", flight hours " + hours
                + ", condition: " + condition + ", price $" + price + ". " + info
                + " Photos: " + String.join(" ", saved);
        send(InquiryType.SELL, fullName, email, phone, message, flash);
        return "redirect:/sell";
    }

    @PostMapping("/partner")
    public String partner(@RequestParam String company, @RequestParam String fullName,
                          @RequestParam String business, @RequestParam String phone,
                          @RequestParam String email, @RequestParam String proposal, RedirectAttributes flash) {
        send(InquiryType.PARTNER, fullName, email, phone,
                "Company: " + company + "; business: " + business + "; proposal: " + proposal, flash);
        return "redirect:/partner";
    }

    private void send(InquiryType type, String name, String email, String phone, String message,
                      RedirectAttributes flash) {
        Inquiry q = new Inquiry();
        q.setType(type);
        q.setFullName(name);
        q.setEmail(email);
        q.setPhone(phone);
        q.setMessage(message);
        try {
            inquiryService.create(q);
            flash.addFlashAttribute("successKey", "inquiry.sent");
        } catch (AppException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
    }
}
