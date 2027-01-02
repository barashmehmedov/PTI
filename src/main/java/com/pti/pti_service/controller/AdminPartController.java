package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.PartForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.service.PartCatalogService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

@Controller
@RequestMapping("/admin/parts")
public class AdminPartController {

    private final PartCatalogService partCatalogService;

    public AdminPartController(PartCatalogService partCatalogService) {
        this.partCatalogService = partCatalogService;
    }

    @GetMapping
    public String partsPage(Model model) {
        if (!model.containsAttribute("partForm")) {
            model.addAttribute("partForm", new PartForm());
        }
        model.addAttribute("parts", partCatalogService.getAllParts());
        return "admin/parts";
    }

    @PostMapping
    public String createPart(
            @Valid @ModelAttribute("partForm") PartForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("parts", partCatalogService.getAllParts());
            return "admin/parts";
        }
        try {
            partCatalogService.createPart(form, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Резервната част е добавена.");
            return "redirect:/admin/parts";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("parts", partCatalogService.getAllParts());
            return "admin/parts";
        }
    }

    @PostMapping("/{id}/update")
    public String updatePart(
            @PathVariable Long id,
            @RequestParam("unitPrice") BigDecimal unitPrice,
            @RequestParam("stockQty") Integer stockQty,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            partCatalogService.updatePart(id, unitPrice, stockQty, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Данните на частта са обновени.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/parts";
    }
}