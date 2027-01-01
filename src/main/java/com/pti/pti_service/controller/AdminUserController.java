package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.CategoryForm;
import com.pti.pti_service.dto.StaffForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.service.UserManagementService;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/admin")
public class AdminUserController {

    private final UserManagementService userManagementService;

    public AdminUserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping("/staff")
    public String staffPage(Model model) {
        if (!model.containsAttribute("staffForm")) {
            model.addAttribute("staffForm", new StaffForm());
        }
        populateStaffModel(model);
        return "admin/staff";
    }

    @PostMapping("/staff")
    public String createStaff(
            @Valid @ModelAttribute("staffForm") StaffForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateStaffModel(model);
            return "admin/staff";
        }
        try {
            userManagementService.createStaff(form, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Служителят е създаден успешно.");
            return "redirect:/admin/staff";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateStaffModel(model);
            return "admin/staff";
        }
    }

    @PostMapping("/staff/{id}/specializations")
    public String updateSpecializations(
            @PathVariable Long id,
            @RequestParam(value = "categoryIds", required = false) List<Long> categoryIds,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            userManagementService.updateTechnicianSpecializations(id, categoryIds, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Специализациите са обновени.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/staff";
    }

    @PostMapping("/staff/{id}/toggle")
    public String toggleUser(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            userManagementService.toggleUserEnabled(id, actor.getId(), actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Статусът на акаунта е променен.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/staff";
    }

    @GetMapping("/categories")
    public String categoriesPage(Model model) {
        if (!model.containsAttribute("categoryForm")) {
            model.addAttribute("categoryForm", new CategoryForm());
        }
        model.addAttribute("categories", userManagementService.getAllCategories());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String createCategory(
            @Valid @ModelAttribute("categoryForm") CategoryForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", userManagementService.getAllCategories());
            return "admin/categories";
        }
        try {
            userManagementService.createCategory(form, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Категорията е добавена.");
            return "redirect:/admin/categories";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", userManagementService.getAllCategories());
            return "admin/categories";
        }
    }

    private void populateStaffModel(Model model) {
        model.addAttribute("receptionists", userManagementService.getUsersByRole(Role.RECEPTIONIST));
        model.addAttribute("technicians", userManagementService.getUsersByRole(Role.TECHNICIAN));
        model.addAttribute("categories", userManagementService.getAllCategories());
    }
}