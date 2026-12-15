package kg.helicopterflight.controller.customer;

import kg.helicopterflight.model.Review;
import kg.helicopterflight.service.ReviewService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/** Gives the home page and the About page the reviews (through the service). */
@ControllerAdvice(assignableTypes = {HomeController.class, AboutController.class})
public class ReviewAdvice {

    private final ReviewService reviewService;

    public ReviewAdvice(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @ModelAttribute("reviews")
    public List<Review> reviews() {
        return reviewService.findAll();
    }
}
