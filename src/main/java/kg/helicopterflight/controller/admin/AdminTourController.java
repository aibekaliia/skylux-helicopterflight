package kg.helicopterflight.controller.admin;

import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.Tour;
import kg.helicopterflight.service.HelicopterService;
import kg.helicopterflight.service.RegionService;
import kg.helicopterflight.service.TourService;
import kg.helicopterflight.service.TranslationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin CRUD for tours, their helicopters (N:M) and their departure dates. */
@Controller
@RequestMapping("/admin/tours")
public class AdminTourController {

    private final TourService tourService;
    private final RegionService regionService;
    private final HelicopterService helicopterService;
    private final TranslationService translationService;

    public AdminTourController(TourService tourService,
                               RegionService regionService,
                               HelicopterService helicopterService,
                               TranslationService translationService) {
        this.tourService = tourService;
        this.regionService = regionService;
        this.helicopterService = helicopterService;
        this.translationService = translationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tours", tourService.findAll("en"));
        return "admin/tours";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        fillForm(model, new Tour(), new HashMap<String, String>(), new ArrayList<Long>());
        return "admin/tour-form";
    }

    @PostMapping
    public String create(@ModelAttribute("tour") Tour tour,
                          BindingResult bindingResult,
                          @RequestParam(required = false) List<Long> helicopterIds,
                          @RequestParam Map<String, String> params,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        return save(tour, bindingResult, helicopterIds, params, model, redirectAttributes, "Tour added.");
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Tour tour = tourService.get(id, "en");
        fillForm(model, tour, translationService.loadForEdit(TranslationService.TOUR, id),
                tourService.getHelicopterIds(id));
        model.addAttribute("allDepartures", tourService.departuresOf(id));
        return "admin/tour-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("tour") Tour tour,
                         BindingResult bindingResult,
                         @RequestParam(required = false) List<Long> helicopterIds,
                         @RequestParam Map<String, String> params,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        tourService.get(id, "en");
        tour.setId(id);
        return save(tour, bindingResult, helicopterIds, params, model, redirectAttributes, "Tour updated.");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tourService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Tour deleted.");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/tours";
    }

    // ----- departure dates -----

    @PostMapping("/{id}/departures")
    public String addDeparture(@PathVariable Long id,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                               @RequestParam int seats,
                               RedirectAttributes redirectAttributes) {
        try {
            tourService.addDeparture(id, startDate, seats);
            redirectAttributes.addFlashAttribute("success", "Departure added.");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/tours/" + id + "/edit";
    }

    @PostMapping("/{id}/departures/{departureId}/delete")
    public String deleteDeparture(@PathVariable Long id,
                                  @PathVariable Long departureId,
                                  RedirectAttributes redirectAttributes) {
        try {
            tourService.deleteDeparture(departureId);
            redirectAttributes.addFlashAttribute("success", "Departure deleted.");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/tours/" + id + "/edit";
    }

    // ----- helpers -----

    private String save(Tour tour, BindingResult bindingResult, List<Long> helicopterIds, Map<String, String> params,
                        Model model, RedirectAttributes redirectAttributes, String successMessage) {
        List<Long> selected = helicopterIds == null ? new ArrayList<>() : helicopterIds;
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please enter valid numbers.");
            fillForm(model, tour, params, selected);
            return "admin/tour-form";
        }
        try {
            tourService.save(tour, selected, params);
            redirectAttributes.addFlashAttribute("success", successMessage);
            return "redirect:/admin/tours/" + tour.getId() + "/edit";
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            fillForm(model, tour, params, selected);
            if (tour.getId() != null) {
                model.addAttribute("allDepartures", tourService.departuresOf(tour.getId()));
            }
            return "admin/tour-form";
        }
    }

    private void fillForm(Model model, Tour tour, Map<String, String> tr, List<Long> selectedHelicopterIds) {
        model.addAttribute("tour", tour);
        model.addAttribute("tr", tr);
        model.addAttribute("regions", regionService.findAll("en"));
        model.addAttribute("allHelicopters", helicopterService.findAll("en"));
        model.addAttribute("selectedIds", selectedHelicopterIds);
    }
}
