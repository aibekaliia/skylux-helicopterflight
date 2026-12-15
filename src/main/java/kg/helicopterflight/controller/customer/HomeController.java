package kg.helicopterflight.controller.customer;

import kg.helicopterflight.model.Tour;
import kg.helicopterflight.service.FaqService;
import kg.helicopterflight.service.HelicopterService;
import kg.helicopterflight.service.RegionService;
import kg.helicopterflight.service.TourService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final TourService tourService;
    private final HelicopterService helicopterService;
    private final RegionService regionService;
    private final FaqService faqService;

    public HomeController(TourService tourService,
                          HelicopterService helicopterService,
                          RegionService regionService,
                          FaqService faqService) {
        this.tourService = tourService;
        this.helicopterService = helicopterService;
        this.regionService = regionService;
        this.faqService = faqService;
    }

    @GetMapping("/")
    public String home(Model model) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        List<Tour> tours = tourService.findActive(lang, null);
        model.addAttribute("tours", tours.size() > 4 ? tours.subList(0, 4) : tours);
        model.addAttribute("regions", regionService.findAll(lang));
        List<kg.helicopterflight.model.Helicopter> rent = helicopterService.findForRent(lang);
        model.addAttribute("helicopters", rent.size() > 3 ? rent.subList(0, 3) : rent);
        List<kg.helicopterflight.model.FaqItem> faq = faqService.findAll(lang);
        model.addAttribute("faq", faq.size() > 4 ? faq.subList(0, 4) : faq);
        return "home";
    }

    @GetMapping("/faq")
    public String faq(Model model) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        model.addAttribute("faq", faqService.findAll(lang));
        return "faq";
    }
}
