package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal PtiUserDetails user) {
        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin";
            case RECEPTIONIST -> "redirect:/reception";
            case TECHNICIAN -> "redirect:/technician";
            case CLIENT -> "redirect:/client";
        };
    }

    @GetMapping("/admin")
    public String adminDashboard(@AuthenticationPrincipal PtiUserDetails user, Model model) {
        model.addAttribute("pageTitle", "Администраторски панел");
        model.addAttribute("roleSummary", "Управление на приемчици, техници, категории, специализации, части и справки.");
        model.addAttribute("user", user);
        return "dashboard";
    }

    @GetMapping("/reception")
    public String receptionDashboard(@AuthenticationPrincipal PtiUserDetails user, Model model) {
        model.addAttribute("pageTitle", "Панел приемчик");
        model.addAttribute("roleSummary", "Регистрация на клиенти, приемане на устройства, сервизни заявки и протоколи.");
        model.addAttribute("user", user);
        return "dashboard";
    }

    @GetMapping("/technician")
    public String technicianDashboard(@AuthenticationPrincipal PtiUserDetails user, Model model) {
        model.addAttribute("pageTitle", "Панел техник");
        model.addAttribute("roleSummary", "Диагностика, оферти, вложени части и тестове след ремонт.");
        model.addAttribute("user", user);
        return "dashboard";
    }

    @GetMapping("/client")
    public String clientDashboard(@AuthenticationPrincipal PtiUserDetails user, Model model) {
        model.addAttribute("pageTitle", "Клиентски портал");
        model.addAttribute("roleSummary", "Преглед на собствени устройства, заявки и потвърждение/отказ на оферти.");
        model.addAttribute("user", user);
        return "dashboard";
    }
}