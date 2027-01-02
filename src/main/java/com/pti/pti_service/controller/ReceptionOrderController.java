package com.pti.pti_service.controller;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dto.CreatedOrderInfo;
import com.pti.pti_service.dto.DeviceLookupResult;
import com.pti.pti_service.dto.OrderDetailDto;
import com.pti.pti_service.dto.ServiceOrderIntakeForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.dto.HandoverProtocol;
import com.pti.pti_service.service.RepairWorkflowService;
import com.pti.pti_service.service.ServiceOrderService;
import com.pti.pti_service.service.UserManagementService;
import jakarta.validation.Valid;
import java.util.Optional;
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
@RequestMapping("/reception/orders")
public class ReceptionOrderController {

    private final ServiceOrderService orderService;
    private final UserManagementService userManagementService;
    private final RepairWorkflowService workflowService;

    public ReceptionOrderController(
            ServiceOrderService orderService,
            UserManagementService userManagementService, RepairWorkflowService workflowService
    ) {
        this.orderService = orderService;
        this.userManagementService = userManagementService;
        this.workflowService = workflowService;
    }

    @GetMapping
    public String ordersPage(
            @RequestParam(value = "serial", required = false) String serial,
            Model model
    ) {
        ServiceOrderIntakeForm form = new ServiceOrderIntakeForm();

        if (serial != null && !serial.isBlank()) {
            Optional<DeviceLookupResult> found = orderService.lookupDeviceBySerial(serial);
            if (found.isPresent()) {
                DeviceLookupResult dev = found.get();
                form.setSerialNumber(dev.serialNumber());
                form.setCategoryId(dev.categoryId());
                form.setBrand(dev.brand());
                form.setModel(dev.model());
                form.setClientId(dev.clientId());
                model.addAttribute("lookupResult", dev);
            } else {
                form.setSerialNumber(serial.trim().toUpperCase());
                model.addAttribute("lookupQuery", serial.trim());
                model.addAttribute("lookupNotFound", true);
            }
        }

        model.addAttribute("orderForm", form);
        populateOrdersModel(model);
        return "reception/orders";
    }

    @PostMapping
    public String createOrder(
            @Valid @ModelAttribute("orderForm") ServiceOrderIntakeForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal PtiUserDetails actor,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateOrdersModel(model);
            return "reception/orders";
        }
        try {
            CreatedOrderInfo created = orderService.createOrder(form, actor.getId());
            StringBuilder msg = new StringBuilder();
            msg.append("Създадена е сервизна заявка #").append(created.orderId())
                    .append(" за устройство ").append(created.serialNumber()).append(".");
            if (created.repeatDevice()) {
                msg.append(" (Повторно приемане — предишни заявки: ")
                        .append(created.previousOrderCount()).append(".)");
            }
            if (created.assignedTechnicianName() != null) {
                msg.append(" Назначен техник: ").append(created.assignedTechnicianName()).append(".");
            }
            redirectAttributes.addFlashAttribute("successMessage", msg.toString());
            return "redirect:/reception/orders/" + created.orderId();
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateOrdersModel(model);
            return "reception/orders";
        }
    }

    @GetMapping("/{id}")
    public String orderDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            OrderDetailDto order = orderService.getOrderDetail(id);
            model.addAttribute("order", order);
            model.addAttribute(
                    "eligibleTechnicians",
                    orderService.getEligibleTechniciansForCategory(order.categoryId())
            );
            model.addAttribute("repair", workflowService.getRepairDetail(id));
            return "reception/order-details";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/reception/orders";
        }
    }

    @PostMapping("/{id}/assign")
    public String assignTechnician(
            @PathVariable Long id,
            @RequestParam(value = "technicianId", required = false) Long technicianId,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            orderService.assignTechnician(id, technicianId, actor.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Техникът е назначен успешно.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/reception/orders/" + id;
    }

    @PostMapping("/{id}/deliver")
    public String deliverOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String protocolNo = workflowService.deliverOrder(id, actor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Устройството е предадено. Издаден е приемателен протокол " + protocolNo + "."
            );
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/reception/orders/" + id;
    }

    @PostMapping("/{id}/return")
    public String returnUnrepaired(
            @PathVariable Long id,
            @RequestParam(value = "reason", required = false) String reason,
            @AuthenticationPrincipal PtiUserDetails actor,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String protocolNo = workflowService.returnUnrepaired(id, reason, actor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Устройството е върнато без ремонт с протокол " + protocolNo + "."
            );
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/reception/orders/" + id;
    }

    @GetMapping("/{id}/protocol")
    public String protocol(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            HandoverProtocol protocol = workflowService.buildProtocol(id);
            model.addAttribute("protocol", protocol);
            model.addAttribute("backUrl", "/reception/orders/" + id);
            return "reception/protocol";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/reception/orders/" + id;
        }
    }

    private void populateOrdersModel(Model model) {
        model.addAttribute("categories", userManagementService.getAllCategories());
        model.addAttribute("clients", userManagementService.getUsersByRole(Role.CLIENT));
        model.addAttribute("technicians", orderService.getEnabledTechnicians());
        model.addAttribute("orders", orderService.getAllOrders());
    }

}