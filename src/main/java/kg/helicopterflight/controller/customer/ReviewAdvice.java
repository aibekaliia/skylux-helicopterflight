package kg.helicopterflight.controller.customer;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Gives the home page the reviews from the database. */
@ControllerAdvice(assignableTypes = {HomeController.class, AboutController.class})
public class ReviewAdvice {
    private final JdbcTemplate jdbc;

    public ReviewAdvice(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @ModelAttribute("reviews")
    public List<Map<String, Object>> reviews() {
        return jdbc.queryForList("SELECT * FROM review ORDER BY review_date DESC");
    }
}
