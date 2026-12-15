package kg.helicopterflight.controller.admin;

import kg.helicopterflight.exception.AppException;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.service.HelicopterService;
import kg.helicopterflight.service.TranslationService;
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

import java.util.HashMap;
import java.util.Map;

/** Admin CRUD for helicopters (rent and sale). */
@Controller
@RequestMapping("/admin/helicopters")
public class AdminHelicopterController {

    private final HelicopterService helicopterService;
    private final TranslationService translationService;

    public AdminHelicopterController(HelicopterService helicopterService, TranslationService translationService) {
        this.helicopterService = helicopterService;
        this.translationService = translationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("helicopters", helicopterService.findAll("en"));
        return "admin/helicopters";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("helicopter", new Helicopter());
        model.addAttribute("tr", new HashMap<String, String>());
        return "admin/helicopter-form";
    }

    @PostMapping
    public String create(@ModelAttribute("helicopter") Helicopter helicopter,
                          BindingResult bindingResult,
                          @RequestParam Map<String, String> params,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        return save(helicopter, bindingResult, params, model, redirectAttributes, "Helicopter added.");
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("helicopter", helicopterService.get(id, "en"));
        model.addAttribute("tr", translationService.loadForEdit(TranslationService.HELICOPTER, id));
        return "admin/helicopter-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("helicopter") Helicopter helicopter,
                         BindingResult bindingResult,
                         @RequestParam Map<String, String> params,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        helicopterService.get(id, "en"); // 404 if it does not exist
        helicopter.setId(id);
        return save(helicopter, bindingResult, params, model, redirectAttributes, "Helicopter updated.");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            helicopterService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Helicopter deleted.");
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/helicopters";
    }

    private String save(Helicopter helicopter, BindingResult bindingResult, Map<String, String> params,
                        Model model, RedirectAttributes redirectAttributes, String successMessage) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please enter valid numbers.");
            model.addAttribute("tr", params);
            return "admin/helicopter-form";
        }
        try {
            helicopterService.save(helicopter, params);
            redirectAttributes.addFlashAttribute("success", successMessage);
            return "redirect:/admin/helicopters";
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("tr", params);
            return "admin/helicopter-form";
        }
    }
}
