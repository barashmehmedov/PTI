package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.ClientForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reception/clients")
public class ReceptionClientController {

    private final UserManagementService userManagementService;

    public ReceptionClientController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping
    public String clientsPage(Model model) {
        if (!model.containsAttribute("clientForm")) {
            model.addAttribute("clientForm", new ClientForm());
        }
        model.addAttribute("clients", userManagementService.getUsersByRole(Role.CLIENT));
        return "reception/clients";
    }

    @PostMapping
    public String registerClient(
            @Valid @ModelAttribute("clientForm") ClientForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", userManagementService.getUsersByRole(Role.CLIENT));
            return "reception/clients";
        }
        try {
            userManagementService.registerClient(form, actor.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Клиентът е регистриран успешно.");
            return "redirect:/reception/clients";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("clients", userManagementService.getUsersByRole(Role.CLIENT));
            return "reception/clients";
        }
    }
}

