package kg.helicopterflight.controller.admin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Add, edit and delete demo reviews. */
@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {
    private final JdbcTemplate jdbc;

    public AdminReviewController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", jdbc.queryForList("SELECT * FROM review ORDER BY id"));
        return "admin/reviews";
    }

    @PostMapping
    public String save(@RequestParam(required = false) Long id, @RequestParam String author,
                       @RequestParam int rating, @RequestParam String body) {
        int stars = Math.max(1, Math.min(5, rating));
        if (id == null) {
            jdbc.update("INSERT INTO review (author, rating, body, review_date) VALUES (?, ?, ?, CURRENT_DATE)",
                    author, stars, body);
        } else {
            jdbc.update("UPDATE review SET author = ?, rating = ?, body = ? WHERE id = ?", author, stars, body, id);
        }
        return "redirect:/admin/reviews";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id) {
        jdbc.update("DELETE FROM review WHERE id = ?", id);
        return "redirect:/admin/reviews";
    }
}
