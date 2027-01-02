package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.HandoverProtocol;
import com.pti.pti_service.dto.RepairOrderDetailDto;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.service.RepairWorkflowService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/client")
public class ClientOrderController {

    private final RepairWorkflowService workflowService;

    public ClientOrderController(RepairWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public String myOrders(@AuthenticationPrincipal PtiUserDetails actor, Model model) {
        model.addAttribute("orders", workflowService.getOrdersForClient(actor.getId()));
        return "client/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            RepairOrderDetailDto order = workflowService.getRepairDetailForClient(id, actor.getId());
            model.addAttribute("order", order);
            return "client/order-details";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/client";
        }
    }

    @PostMapping("/orders/{id}/quotes/{quoteId}/approve")
    public String approveQuote(
            @PathVariable Long id,
            @PathVariable Long quoteId,
            @RequestParam(value = "clientComment", required = false) String clientComment,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            workflowService.respondToQuote(id, quoteId, true, clientComment, actor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Офертата е потвърдена. Сервизът може да започне ремонта."
            );
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/client/orders/" + id;
    }

    @PostMapping("/orders/{id}/quotes/{quoteId}/reject")
    public String rejectQuote(
            @PathVariable Long id,
            @PathVariable Long quoteId,
            @RequestParam(value = "clientComment", required = false) String clientComment,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            workflowService.respondToQuote(id, quoteId, false, clientComment, actor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Офертата е отказана. Можете да очаквате нова оферта или да получите устройството без ремонт."
            );
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/client/orders/" + id;
    }

    @GetMapping("/orders/{id}/protocol")
    public String protocol(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            HandoverProtocol protocol = workflowService.buildProtocolForClient(id, actor.getId());
            model.addAttribute("protocol", protocol);
            model.addAttribute("backUrl", "/client/orders/" + id);
            return "reception/protocol";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/client/orders/" + id;
        }
    }
}