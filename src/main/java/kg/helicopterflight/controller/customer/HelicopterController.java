package kg.helicopterflight.controller.customer;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.service.HelicopterService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Rent and Buy pages. */
@Controller
public class HelicopterController {

    private final HelicopterService helicopterService;

    public HelicopterController(HelicopterService helicopterService) {
        this.helicopterService = helicopterService;
    }

    /** Catalog with filters and sorting; data comes from the database. */
    @GetMapping("/helicopters")
    public String catalog(@RequestParam(defaultValue = "") String brand,
                          @RequestParam(defaultValue = "") String model,
                          @RequestParam(required = false) Integer year,
                          @RequestParam(required = false) Integer seats,
                          @RequestParam(required = false) BigDecimal maxPrice,
                          @RequestParam(defaultValue = "") String type,
                          @RequestParam(defaultValue = "") String sort,
                          Model page) {
        LinkedHashSet<Helicopter> all = new LinkedHashSet<>(helicopterService.findForRent(lang()));
        all.addAll(helicopterService.findForSale(lang()));
        boolean sale = type.equals("sale");

        Comparator<Helicopter> byPrice = Comparator.comparing(
                (Helicopter h) -> price(h, sale), Comparator.nullsLast(Comparator.<BigDecimal>naturalOrder()));
        Comparator<Helicopter> byYear = Comparator.comparingInt(Helicopter::getProductionYear);
        Comparator<Helicopter> order = switch (sort) {
            case "priceUp" -> byPrice;
            case "priceDown" -> byPrice.reversed();
            case "newest" -> byYear.reversed();
            case "oldest" -> byYear;
            default -> Comparator.comparing(Helicopter::getFullName);
        };

        List<Helicopter> found = all.stream()
                .filter(h -> brand.isEmpty() || h.getBrand().equals(brand))
                .filter(h -> model.isEmpty() || h.getModel().equals(model))
                .filter(h -> year == null || h.getProductionYear() == year)
                .filter(h -> seats == null || h.getSeats() >= seats)
                .filter(h -> !sale || h.isForSale())
                .filter(h -> !type.equals("rent") || h.isForRent())
                .filter(h -> maxPrice == null
                        || (price(h, sale) != null && price(h, sale).compareTo(maxPrice) <= 0))
                .sorted(order)
                .toList();

        page.addAttribute("helicopters", found);
        page.addAttribute("brands", all.stream().map(Helicopter::getBrand).distinct().sorted().toList());
        page.addAttribute("models", all.stream().map(Helicopter::getModel).distinct().sorted().toList());
        page.addAttribute("years", all.stream().map(Helicopter::getProductionYear).distinct().sorted().toList());
        return "helicopters";
    }

    private BigDecimal price(Helicopter h, boolean sale) {
        return sale ? h.getSalePrice() : h.getRentPricePerHour();
    }

    @GetMapping("/rent")
    public String rent(Model model) {
        model.addAttribute("helicopters", helicopterService.findForRent(lang()));
        return "rent";
    }

    @GetMapping("/rent/{id}")
    public String rentDetails(@PathVariable Long id, Model model) {
        model.addAttribute("helicopter", helicopterService.get(id, lang()));
        model.addAttribute("mode", "rent");
        return "helicopter-details";
    }

    @GetMapping("/buy")
    public String buy(Model model) {
        model.addAttribute("helicopters", helicopterService.findForSale(lang()));
        return "buy";
    }

    @GetMapping("/buy/{id}")
    public String buyDetails(@PathVariable Long id, Model model) {
        model.addAttribute("helicopter", helicopterService.get(id, lang()));
        model.addAttribute("mode", "buy");
        return "helicopter-details";
    }

    private String lang() {
        return LocaleContextHolder.getLocale().getLanguage();
    }
}
