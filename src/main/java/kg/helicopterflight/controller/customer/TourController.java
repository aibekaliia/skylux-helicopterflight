package kg.helicopterflight.controller.customer;

import kg.helicopterflight.service.RegionService;
import kg.helicopterflight.service.TourService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TourController {

    private final TourService tourService;
    private final RegionService regionService;

    public TourController(TourService tourService, RegionService regionService) {
        this.tourService = tourService;
        this.regionService = regionService;
    }

    @GetMapping("/tours")
    public String tours(@RequestParam(required = false) String region, Model model) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        model.addAttribute("tours", tourService.findActive(lang, region));
        model.addAttribute("regions", regionService.findAll(lang));
        model.addAttribute("selectedRegion", region);
        return "tours";
    }

    @GetMapping("/tours/{id}")
    public String details(@PathVariable Long id, Model model) {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        model.addAttribute("tour", tourService.get(id, lang));
        return "tour-details";
    }
}
