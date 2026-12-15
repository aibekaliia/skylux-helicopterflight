package kg.helicopterflight.controller.admin;

import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.config.SessionKeys;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.service.SettingsService;
import kg.helicopterflight.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** Admin: WhatsApp link, email, phone, address, Instagram, hero video and the admin password. */
@Controller
@RequestMapping("/admin/settings")
public class AdminSettingsController {

    private final SettingsService settingsService;
    private final UserService userService;

    public AdminSettingsController(SettingsService settingsService, UserService userService) {
        this.settingsService = settingsService;
        this.userService = userService;
    }

    @GetMapping
    public String form() {
        return "admin/settings"; // the current values are in the model attribute "site"
    }

    @PostMapping("/password")
    public String password(@RequestParam String current, @RequestParam String fresh,
                           HttpSession session, RedirectAttributes flash) {
        Long id = (Long) session.getAttribute(SessionKeys.USER_ID);
        try {
            userService.changePassword(id, current, fresh);
            flash.addFlashAttribute("success", "Password changed.");
        } catch (AppException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/settings";
    }

    @PostMapping
    public String save(@RequestParam Map<String, String> params, RedirectAttributes redirectAttributes) {
        settingsService.update(params);
        redirectAttributes.addFlashAttribute("success", "Settings saved.");
        return "redirect:/admin/settings";
    }
}
