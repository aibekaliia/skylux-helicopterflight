package kg.helicopterflight.controller.customer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.helicopterflight.config.SessionKeys;
import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Registration, login and logout. */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        @RequestParam(required = false) String next,
                        HttpServletRequest request,
                        Model model) {
        try {
            AppUser user = userService.login(email, password);
            startSession(request, user);
            if (isSafe(next)) {
                return "redirect:" + next;
            }
            return user.isAdmin() ? "redirect:/admin" : "redirect:/account";
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("next", next);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName,
                           @RequestParam String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam String password,
                           HttpServletRequest request,
                           Model model) {
        try {
            AppUser user = userService.register(fullName, email, phone, password);
            startSession(request, user);
            return "redirect:/account";
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            return "register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.USER_ID);
        session.removeAttribute(SessionKeys.ROLE);
        return "redirect:/";
    }

    private void startSession(HttpServletRequest request, AppUser user) {
        HttpSession session = request.getSession();
        request.changeSessionId(); // protects against session fixation
        session.setAttribute(SessionKeys.USER_ID, user.getId());
        session.setAttribute(SessionKeys.ROLE, user.getRole().name());
    }

    /** Only paths inside our site are allowed after login. */
    private boolean isSafe(String next) {
        return next != null && next.startsWith("/") && !next.startsWith("//") && !next.contains("://");
    }
}
