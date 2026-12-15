package kg.helicopterflight.controller.admin;

import kg.helicopterflight.service.SettingsService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** Admin: WhatsApp link, email, phone, address, Instagram and the hero video of the site. */
@Controller
@RequestMapping("/admin/settings")
public class AdminSettingsController {

    private final SettingsService settingsService;

    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public AdminSettingsController(SettingsService settingsService,
                                   org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.settingsService = settingsService;
    }

    @GetMapping
    public String form() {
        return "admin/settings"; // the current values are in the model attribute "site"
    }

    @PostMapping("/password")
    public String password(@RequestParam String current, @RequestParam String fresh,
                           jakarta.servlet.http.HttpSession session, RedirectAttributes flash) {
        Long id = (Long) session.getAttribute(kg.helicopterflight.config.SessionKeys.USER_ID);
        String hash = jdbc.queryForObject("SELECT password_hash FROM app_user WHERE id = ?", String.class, id);
        var encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        if (fresh.length() < 6 || !encoder.matches(current, hash)) {
            flash.addFlashAttribute("error", "Wrong current password, or the new one is too short.");
        } else {
            jdbc.update("UPDATE app_user SET password_hash = ? WHERE id = ?", encoder.encode(fresh), id);
            flash.addFlashAttribute("success", "Password changed.");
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
