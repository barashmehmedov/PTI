package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.DiagnosisForm;
import com.pti.pti_service.dto.OrderPartForm;
import com.pti.pti_service.dto.QuoteForm;
import com.pti.pti_service.dto.RepairOrderDetailDto;
import com.pti.pti_service.dto.TestResultForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.TestResult;
import com.pti.pti_service.service.PartCatalogService;
import com.pti.pti_service.service.RepairWorkflowService;
import com.pti.pti_service.strategy.PricingCalculation;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/technician")
public class TechnicianOrderController {

    private final RepairWorkflowService workflowService;
    private final PartCatalogService partCatalogService;

    public TechnicianOrderController(
            RepairWorkflowService workflowService,
            PartCatalogService partCatalogService
    ) {
        this.workflowService = workflowService;
        this.partCatalogService = partCatalogService;
    }

    @GetMapping
    public String myOrders(@AuthenticationPrincipal PtiUserDetails actor, Model model) {
        boolean adminView = actor.getRole() == Role.ADMIN;
        model.addAttribute("orders", workflowService.getOrdersForTechnician(actor.getId(), adminView));
        model.addAttribute("isAdminView", adminView);
        return "technician/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            RepairOrderDetailDto order = workflowService.getRepairDetailForTechnician(id, actor);
            populateDetailModel(model, order);
            return "technician/order-details";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/technician";
        }
    }

    @PostMapping("/orders/{id}/diagnosis")
    public String saveDiagnosis(
            @PathVariable Long id,
            @Valid @ModelAttribute("diagnosisForm") DiagnosisForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderWithErrors(id, actor, model, redirectAttributes);
        }
        try {
            workflowService.saveDiagnosis(id, form, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Диагностиката е записана.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    @PostMapping("/orders/{id}/quotes")
    public String createQuote(
            @PathVariable Long id,
            @Valid @ModelAttribute("quoteForm") QuoteForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderWithErrors(id, actor, model, redirectAttributes);
        }
        try {
            PricingCalculation calc = workflowService.createQuote(id, form, actor);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Офертата е създадена (" + calc.totalCost() + " EUR). " + calc.summaryNote()
            );
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    @PostMapping("/orders/{id}/start-repair")
    public String startRepair(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            workflowService.startRepair(id, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Ремонтът е стартиран.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    @PostMapping("/orders/{id}/parts")
    public String addPart(
            @PathVariable Long id,
            @Valid @ModelAttribute("orderPartForm") OrderPartForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderWithErrors(id, actor, model, redirectAttributes);
        }
        try {
            workflowService.addOrderPart(id, form, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Частта е отчетена към заявката.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    @PostMapping("/orders/{id}/parts/{orderPartId}/remove")
    public String removePart(
            @PathVariable Long id,
            @PathVariable Long orderPartId,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            workflowService.removeOrderPart(id, orderPartId, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Частта е върната в склада.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    @PostMapping("/orders/{id}/test")
    public String recordTest(
            @PathVariable Long id,
            @Valid @ModelAttribute("testResultForm") TestResultForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderWithErrors(id, actor, model, redirectAttributes);
        }
        try {
            workflowService.recordTestResult(id, form, actor);
            String msg = form.getTestResult() == TestResult.PASSED
                    ? "Тестът е успешен — устройството е готово за получаване."
                    : "Тестът е неуспешен — заявката остава в ремонт.";
            redirectAttributes.addFlashAttribute("successMessage", msg);
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/orders/" + id;
    }

    private String renderWithErrors(
            Long id,
            PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            RepairOrderDetailDto order = workflowService.getRepairDetailForTechnician(id, actor);
            populateDetailModel(model, order);
            model.addAttribute("errorMessage", "Моля, проверете въведените данни във формата.");
            return "technician/order-details";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/technician";
        }
    }

    private void populateDetailModel(Model model, RepairOrderDetailDto order) {
        model.addAttribute("order", order);
        if (!model.containsAttribute("diagnosisForm")) {
            DiagnosisForm df = new DiagnosisForm();
            df.setDiagnosticNotes(order.diagnosticNotes());
            model.addAttribute("diagnosisForm", df);
        }
        if (!model.containsAttribute("quoteForm")) {
            QuoteForm qf = new QuoteForm();
            qf.setPartsCost(order.partsTotal());
            model.addAttribute("quoteForm", qf);
        }
        if (!model.containsAttribute("orderPartForm")) {
            model.addAttribute("orderPartForm", new OrderPartForm());
        }
        if (!model.containsAttribute("testResultForm")) {
            TestResultForm tf = new TestResultForm();
            tf.setTestResult(order.testResult());
            tf.setTestNotes(order.testNotes());
            model.addAttribute("testResultForm", tf);
        }
        model.addAttribute("catalogParts", partCatalogService.getAllParts());
        model.addAttribute("testResults", TestResult.values());
    }
}