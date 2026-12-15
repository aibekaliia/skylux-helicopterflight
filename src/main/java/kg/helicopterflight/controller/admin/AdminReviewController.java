package kg.helicopterflight.controller.admin;

import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Add, edit and delete reviews. The controller only calls the service. */
@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", reviewService.findAll());
        return "admin/reviews";
    }

    @PostMapping
    public String save(@RequestParam(required = false) Long id, @RequestParam String author,
                       @RequestParam int rating, @RequestParam String body,
                       RedirectAttributes redirectAttributes) {
        try {
            reviewService.save(id, author, rating, body);
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reviews";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id) {
        reviewService.delete(id);
        return "redirect:/admin/reviews";
    }
}
