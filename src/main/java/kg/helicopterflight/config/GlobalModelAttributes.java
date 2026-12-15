package kg.helicopterflight.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.service.SettingsService;
import kg.helicopterflight.service.UserService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.LinkedHashMap;
import java.util.Map;

/** Data that every page needs: current user, contacts, language list. */
@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;
    private final SettingsService settingsService;

    public GlobalModelAttributes(UserService userService, SettingsService settingsService) {
        this.userService = userService;
        this.settingsService = settingsService;
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(SessionKeys.USER_ID);
        if (id instanceof Long) {
            return userService.find((Long) id).orElse(null);
        }
        return null;
    }

    @ModelAttribute("site")
    public Map<String, String> site() {
        return settingsService.findAll();
    }

    @ModelAttribute("lang")
    public String lang() {
        return LocaleContextHolder.getLocale().getLanguage();
    }

    @ModelAttribute("languages")
    public Map<String, String> languages() {
        Map<String, String> languages = new LinkedHashMap<>();
        languages.put("en", "English");
        languages.put("ru", "Русский");
        languages.put("ky", "Кыргызча");
        languages.put("ko", "한국어");
        languages.put("de", "Deutsch");
        languages.put("it", "Italiano");
        languages.put("pt", "Português");
        languages.put("es", "Español");
        languages.put("zh", "中文");
        languages.put("ja", "日本語");
        return languages;
    }
}
