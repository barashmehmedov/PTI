package com.pti.pti_service.service;

import com.pti.pti_service.config.PtiUserDetails;
import com.pti.pti_service.dao.OrderPartRepository;
import com.pti.pti_service.dao.OrderStatusHistoryRepository;
import com.pti.pti_service.dao.PartRepository;
import com.pti.pti_service.dao.QuoteRepository;
import com.pti.pti_service.dao.ServiceOrderRepository;
import com.pti.pti_service.dao.UserRepository;
import com.pti.pti_service.dto.DiagnosisForm;
import com.pti.pti_service.dto.HandoverProtocol;
import com.pti.pti_service.dto.OrderPartDto;
import com.pti.pti_service.dto.OrderPartForm;
import com.pti.pti_service.dto.OrderStatusLabels;
import com.pti.pti_service.dto.OrderSummaryDto;
import com.pti.pti_service.dto.QuoteDto;
import com.pti.pti_service.dto.QuoteForm;
import com.pti.pti_service.dto.RepairOrderDetailDto;
import com.pti.pti_service.dto.StatusHistoryDto;
import com.pti.pti_service.dto.TestResultForm;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Device;
import com.pti.pti_service.model.OrderPart;
import com.pti.pti_service.model.OrderStatus;
import com.pti.pti_service.model.OrderStatusHistory;
import com.pti.pti_service.model.Part;
import com.pti.pti_service.model.Quote;
import com.pti.pti_service.model.QuoteStatus;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.ServiceOrder;
import com.pti.pti_service.model.TestResult;
import com.pti.pti_service.model.User;
import com.pti.pti_service.strategy.PricingCalculation;
import com.pti.pti_service.strategy.PricingStrategyResolver;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepairWorkflowService {

    private static final Logger log = LogManager.getLogger(RepairWorkflowService.class);
    private static final Set<OrderStatus> CLOSED_STATUSES = EnumSet.of(
            OrderStatus.DELIVERED,
            OrderStatus.RETURNED_UNREPAIRED
    );
    private static final Set<OrderStatus> QUOTE_ALLOWED_STATUSES = EnumSet.of(
            OrderStatus.DIAGNOSING,
            OrderStatus.AWAITING_APPROVAL,
            OrderStatus.REJECTED
    );
    private static final Set<OrderStatus> DIAGNOSIS_ALLOWED_STATUSES = EnumSet.of(
            OrderStatus.RECEIVED,
            OrderStatus.DIAGNOSING,
            OrderStatus.AWAITING_APPROVAL,
            OrderStatus.APPROVED,
            OrderStatus.REJECTED,
            OrderStatus.IN_REPAIR
    );
    private static final Set<OrderStatus> RETURN_UNREPAIRED_STATUSES = EnumSet.of(
            OrderStatus.DIAGNOSING,
            OrderStatus.AWAITING_APPROVAL,
            OrderStatus.REJECTED
    );

    private final ServiceOrderRepository orderRepository;
    private final QuoteRepository quoteRepository;
    private final PartRepository partRepository;
    private final OrderPartRepository orderPartRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final PricingStrategyResolver pricingStrategyResolver;

    public RepairWorkflowService(
            ServiceOrderRepository orderRepository,
            QuoteRepository quoteRepository,
            PartRepository partRepository,
            OrderPartRepository orderPartRepository,
            OrderStatusHistoryRepository historyRepository,
            UserRepository userRepository,
            PricingStrategyResolver pricingStrategyResolver
    ) {
        this.orderRepository = orderRepository;
        this.quoteRepository = quoteRepository;
        this.partRepository = partRepository;
        this.orderPartRepository = orderPartRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.pricingStrategyResolver = pricingStrategyResolver;
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrdersForTechnician(Long technicianId, boolean adminView) {
        LocalDate today = LocalDate.now();
        List<ServiceOrder> orders = adminView
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByTechnicianIdOrderByDueDateAsc(technicianId);
        return orders.stream()
                .map(o -> toSummary(o, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrdersForClient(Long clientId) {
        LocalDate today = LocalDate.now();
        return orderRepository.findByDeviceClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(o -> toSummary(o, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairOrderDetailDto getRepairDetail(Long orderId) {
        ServiceOrder order = findOrder(orderId);
        return toRepairDetail(order);
    }

    @Transactional(readOnly = true)
    public RepairOrderDetailDto getRepairDetailForTechnician(Long orderId, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);
        return toRepairDetail(order);
    }

    @Transactional(readOnly = true)
    public RepairOrderDetailDto getRepairDetailForClient(Long orderId, Long clientId) {
        ServiceOrder order = findOrder(orderId);
        verifyClientOwnership(order, clientId);
        return toRepairDetail(order);
    }

    @Transactional
    public void saveDiagnosis(Long orderId, DiagnosisForm form, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (!DIAGNOSIS_ALLOWED_STATUSES.contains(order.getStatus())) {
            throw new BusinessException("Диагностиката не може да се редактира при текущия статус.");
        }

        User user = findUser(actor.getId());
        OrderStatus previous = order.getStatus();
        order.setDiagnosticNotes(form.getDiagnosticNotes().trim());
        if (previous == OrderStatus.RECEIVED) {
            order.setStatus(OrderStatus.DIAGNOSING);
        }
        orderRepository.save(order);

        historyRepository.save(new OrderStatusHistory(
                order,
                previous,
                order.getStatus(),
                user,
                "Записани/обновени бележки от диагностика."
        ));
        log.info("Order #{} diagnosis saved by '{}'", orderId, actor.getUsername());
    }

    @Transactional
    public PricingCalculation createQuote(Long orderId, QuoteForm form, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (!QUOTE_ALLOWED_STATUSES.contains(order.getStatus())) {
            throw new BusinessException("Оферта може да се изготвя само по време на диагностика или след отказ.");
        }
        if (order.getDiagnosticNotes() == null || order.getDiagnosticNotes().isBlank()) {
            throw new BusinessException("Първо запишете бележки от диагностиката.");
        }

        User user = findUser(actor.getId());
        LocalDateTime now = LocalDateTime.now();

        List<Quote> existingQuotes = quoteRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        for (Quote q : existingQuotes) {
            if (q.getStatus() == QuoteStatus.PENDING) {
                q.setStatus(QuoteStatus.REJECTED);
                q.setRespondedAt(now);
                q.setClientComment("Заменена от нова оферта.");
                quoteRepository.save(q);
            }
        }

        PricingCalculation calc = pricingStrategyResolver
                .resolve(order.isWarranty())
                .calculate(form.getLaborCost(), form.getPartsCost());

        String combinedNotes = buildQuoteNotes(form.getNotes(), calc.summaryNote());

        Quote quote = new Quote();
        quote.setOrder(order);
        quote.setLaborCost(calc.laborCost());
        quote.setPartsCost(calc.partsCost());
        quote.setTotalCost(calc.totalCost());
        quote.setNotes(combinedNotes);

        OrderStatus previous = order.getStatus();
        if (calc.requiresClientApproval()) {
            quote.setStatus(QuoteStatus.PENDING);
            order.setStatus(OrderStatus.AWAITING_APPROVAL);
        } else {
            quote.setStatus(QuoteStatus.APPROVED);
            quote.setRespondedAt(now);
            quote.setClientComment("Автоматично потвърдена (гаранционна заявка).");
            order.setStatus(OrderStatus.APPROVED);
        }

        quoteRepository.save(quote);
        orderRepository.save(order);

        String historyNote = calc.requiresClientApproval()
                ? "Изготвена оферта #" + quote.getId() + " на стойност " + calc.totalCost() + " EUR — очаква клиент."
                : "Гаранционна оферта #" + quote.getId() + " (0.00 EUR) — автоматично одобрена.";
        historyRepository.save(new OrderStatusHistory(
                order,
                previous,
                order.getStatus(),
                user,
                historyNote
        ));

        log.info("Order #{} quote #{} created by '{}' (warranty={}, total={})",
                orderId, quote.getId(), actor.getUsername(), order.isWarranty(), calc.totalCost());
        return calc;
    }

    @Transactional
    public void respondToQuote(
            Long orderId,
            Long quoteId,
            boolean approve,
            String clientComment,
            Long clientId
    ) {
        ServiceOrder order = findOrder(orderId);
        verifyClientOwnership(order, clientId);

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new BusinessException("Офертата не е намерена."));
        if (!quote.getOrder().getId().equals(orderId)) {
            throw new BusinessException("Офертата не принадлежи към тази заявка.");
        }
        if (quote.getStatus() != QuoteStatus.PENDING || order.getStatus() != OrderStatus.AWAITING_APPROVAL) {
            throw new BusinessException("Тази оферта вече не очаква отговор.");
        }

        User client = findUser(clientId);
        String comment = normalizeOptional(clientComment);
        OrderStatus previous = order.getStatus();

        quote.setStatus(approve ? QuoteStatus.APPROVED : QuoteStatus.REJECTED);
        quote.setClientComment(comment);
        quote.setRespondedAt(LocalDateTime.now());
        order.setStatus(approve ? OrderStatus.APPROVED : OrderStatus.REJECTED);

        quoteRepository.save(quote);
        orderRepository.save(order);

        String actionText = approve ? "Клиентът потвърди оферта #" : "Клиентът отказа оферта #";
        String note = actionText + quote.getId() + (comment != null ? ": " + comment : ".");
        historyRepository.save(new OrderStatusHistory(order, previous, order.getStatus(), client, note));

        log.info("Client '{}' {} quote #{} on order #{}",
                client.getUsername(), approve ? "APPROVED" : "REJECTED", quoteId, orderId);
    }

    @Transactional
    public void startRepair(Long orderId, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (order.getStatus() == OrderStatus.AWAITING_APPROVAL) {
            throw new BusinessException("Платеният ремонт не може да започне преди потвърждение на офертата от клиента.");
        }
        if (order.getStatus() == OrderStatus.REJECTED) {
            throw new BusinessException("Офертата е отказана. Изгответе нова оферта или върнете устройството без ремонт.");
        }
        if (order.getStatus() != OrderStatus.APPROVED) {
            throw new BusinessException("Ремонтът може да стартира само след одобрена оферта.");
        }

        User user = findUser(actor.getId());
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.IN_REPAIR);
        orderRepository.save(order);

        historyRepository.save(new OrderStatusHistory(
                order, previous, OrderStatus.IN_REPAIR, user, "Започнат ремонт."
        ));
        log.info("Order #{} moved to IN_REPAIR by '{}'", orderId, actor.getUsername());
    }

    @Transactional
    public void addOrderPart(Long orderId, OrderPartForm form, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (order.getStatus() != OrderStatus.IN_REPAIR) {
            throw new BusinessException("Резервни части могат да се влагат само докато заявката е в ремонт.");
        }

        Part part = partRepository.findById(form.getPartId())
                .orElseThrow(() -> new BusinessException("Избраната резервна част не е намерена."));
        int qty = form.getQuantity();
        if (part.getStockQty() < qty) {
            throw new BusinessException(
                    "Недостатъчна наличност за \"" + part.getName() + "\". Налични: " + part.getStockQty() + " бр."
            );
        }

        part.setStockQty(part.getStockQty() - qty);
        partRepository.save(part);

        Optional<OrderPart> existingOpt = orderPartRepository.findByOrderIdAndPartId(orderId, part.getId());
        if (existingOpt.isPresent()) {
            OrderPart existing = existingOpt.get();
            existing.setQuantity(existing.getQuantity() + qty);
            orderPartRepository.save(existing);
        } else {
            OrderPart op = new OrderPart();
            op.setOrder(order);
            op.setPart(part);
            op.setQuantity(qty);
            op.setUnitPriceAtUse(part.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
            orderPartRepository.save(op);
        }

        log.info("Order #{} consumed {} x part '{}' (unitPriceAtUse={}) by '{}'",
                orderId, qty, part.getSku(), part.getUnitPrice(), actor.getUsername());
    }

    @Transactional
    public void removeOrderPart(Long orderId, Long orderPartId, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (order.getStatus() != OrderStatus.IN_REPAIR) {
            throw new BusinessException("Вложени части могат да се премахват само докато заявката е в ремонт.");
        }

        OrderPart op = orderPartRepository.findById(orderPartId)
                .orElseThrow(() -> new BusinessException("Записът за вложена част не е намерен."));
        if (!op.getOrder().getId().equals(orderId)) {
            throw new BusinessException("Частта не принадлежи към тази заявка.");
        }

        Part part = op.getPart();
        part.setStockQty(part.getStockQty() + op.getQuantity());
        partRepository.save(part);
        orderPartRepository.delete(op);

        log.info("Order #{} removed {} x part '{}' back to stock by '{}'",
                orderId, op.getQuantity(), part.getSku(), actor.getUsername());
    }

    @Transactional
    public void recordTestResult(Long orderId, TestResultForm form, PtiUserDetails actor) {
        ServiceOrder order = findOrder(orderId);
        verifyTechnicianAccess(order, actor);

        if (order.getStatus() != OrderStatus.IN_REPAIR) {
            throw new BusinessException("Тест след ремонт може да се запише само за заявка в ремонт.");
        }

        User user = findUser(actor.getId());
        String notes = normalizeOptional(form.getTestNotes());
        order.setTestResult(form.getTestResult());
        order.setTestNotes(notes);

        String testLabel = testResultLabel(form.getTestResult());
        historyRepository.save(new OrderStatusHistory(
                order,
                OrderStatus.IN_REPAIR,
                OrderStatus.TESTED,
                user,
                "Тест след ремонт: " + testLabel + (notes != null ? " — " + notes : "")
        ));

        if (form.getTestResult() == TestResult.PASSED) {
            order.setStatus(OrderStatus.READY_FOR_PICKUP);
            order.setCompletedAt(LocalDateTime.now());
            historyRepository.save(new OrderStatusHistory(
                    order,
                    OrderStatus.TESTED,
                    OrderStatus.READY_FOR_PICKUP,
                    user,
                    "Устройството премина тестовете и е готово за получаване."
            ));
        } else {
            order.setStatus(OrderStatus.IN_REPAIR);
            historyRepository.save(new OrderStatusHistory(
                    order,
                    OrderStatus.TESTED,
                    OrderStatus.IN_REPAIR,
                    user,
                    "Върната обратно в ремонт за отстраняване на забележките."
            ));
        }

        orderRepository.save(order);
        log.info("Order #{} test recorded: {} (new status={}) by '{}'",
                orderId, form.getTestResult(), order.getStatus(), actor.getUsername());
    }

    @Transactional
    public String deliverOrder(Long orderId, Long actorId) {
        ServiceOrder order = findOrder(orderId);
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new BusinessException("Само заявка със статус „Готова за получаване“ може да бъде предадена.");
        }

        User actor = findUser(actorId);
        LocalDateTime now = LocalDateTime.now();
        String protocolNo = ensureProtocolNumber(order);

        if (order.getCompletedAt() == null) {
            order.setCompletedAt(now);
        }
        order.setDeliveredAt(now);
        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        historyRepository.save(new OrderStatusHistory(
                order,
                OrderStatus.READY_FOR_PICKUP,
                OrderStatus.DELIVERED,
                actor,
                "Предадено на клиента с приемателен протокол " + protocolNo + "."
        ));
        log.info("Order #{} delivered with protocol {} by '{}'", orderId, protocolNo, actor.getUsername());
        return protocolNo;
    }

    @Transactional
    public String returnUnrepaired(Long orderId, String reason, Long actorId) {
        ServiceOrder order = findOrder(orderId);
        if (!RETURN_UNREPAIRED_STATUSES.contains(order.getStatus())) {
            throw new BusinessException("При текущия статус устройството не може да бъде върнато без ремонт.");
        }

        User actor = findUser(actorId);
        LocalDateTime now = LocalDateTime.now();
        String cleanReason = normalizeOptional(reason);

        for (Quote q : quoteRepository.findByOrderIdOrderByCreatedAtDesc(orderId)) {
            if (q.getStatus() == QuoteStatus.PENDING) {
                q.setStatus(QuoteStatus.REJECTED);
                q.setRespondedAt(now);
                q.setClientComment("Заявката е затворена — върнато без ремонт.");
                quoteRepository.save(q);
            }
        }

        OrderStatus previous = order.getStatus();
        String protocolNo = ensureProtocolNumber(order);
        order.setStatus(OrderStatus.RETURNED_UNREPAIRED);
        order.setCompletedAt(now);
        order.setDeliveredAt(now);
        orderRepository.save(order);

        String note = "Върнато без ремонт с протокол " + protocolNo
                + (cleanReason != null ? ". Причина: " + cleanReason : ".");
        historyRepository.save(new OrderStatusHistory(
                order, previous, OrderStatus.RETURNED_UNREPAIRED, actor, note
        ));
        log.info("Order #{} returned unrepaired with protocol {} by '{}'", orderId, protocolNo, actor.getUsername());
        return protocolNo;
    }

    @Transactional(readOnly = true)
    public HandoverProtocol buildProtocol(Long orderId) {
        ServiceOrder order = findOrder(orderId);
        return buildProtocolInternal(order);
    }

    @Transactional(readOnly = true)
    public HandoverProtocol buildProtocolForClient(Long orderId, Long clientId) {
        ServiceOrder order = findOrder(orderId);
        verifyClientOwnership(order, clientId);
        return buildProtocolInternal(order);
    }

    private HandoverProtocol buildProtocolInternal(ServiceOrder order) {
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP && !CLOSED_STATUSES.contains(order.getStatus())) {
            throw new BusinessException("Приемателен протокол е наличен само за готови или приключени заявки.");
        }

        Device device = order.getDevice();
        User client = device.getClient();
        List<OrderPartDto> parts = loadOrderParts(order.getId());
        BigDecimal partsTotal = sumParts(parts);

        BigDecimal agreedTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String paymentNote;

        if (order.isWarranty()) {
            paymentNote = "Гаранционен ремонт — без заплащане от клиента (0.00 EUR).";
        } else if (order.getStatus() == OrderStatus.RETURNED_UNREPAIRED) {
            paymentNote = "Устройството е върнато без извършен ремонт.";
        } else {
            Optional<Quote> approved = quoteRepository.findByOrderIdOrderByCreatedAtDesc(order.getId()).stream()
                    .filter(q -> q.getStatus() == QuoteStatus.APPROVED)
                    .findFirst();
            if (approved.isPresent()) {
                agreedTotal = approved.get().getTotalCost().setScale(2, RoundingMode.HALF_UP);
                paymentNote = "Дължима сума по потвърдена оферта #" + approved.get().getId()
                        + " (труд: " + approved.get().getLaborCost()
                        + " EUR, части по оферта: " + approved.get().getPartsCost() + " EUR).";
            } else {
                agreedTotal = partsTotal;
                paymentNote = "Стойност на вложените части.";
            }
        }

        String displayProtocolNo = order.getProtocolNumber() != null
                ? order.getProtocolNumber()
                : "ЧЕРНОВА-" + order.getId();

        return HandoverProtocol.builder()
                .protocolNumber(displayProtocolNo)
                .orderId(order.getId())
                .outcomeLabel(OrderStatusLabels.label(order.getStatus()))
                .warranty(order.isWarranty())
                .clientName(client.getFullName())
                .clientEmail(client.getEmail())
                .clientPhone(client.getPhone())
                .categoryName(device.getCategory().getName())
                .brand(device.getBrand())
                .model(device.getModel())
                .serialNumber(device.getSerialNumber())
                .accessories(order.getAccessories())
                .reportedDefect(order.getReportedDefect())
                .diagnosticNotes(order.getDiagnosticNotes())
                .testResultLabel(testResultLabel(order.getTestResult()))
                .testNotes(order.getTestNotes())
                .receptionistName(order.getReceptionist().getFullName())
                .technicianName(order.getTechnician() != null ? order.getTechnician().getFullName() : null)
                .receivedAt(order.getCreatedAt())
                .completedAt(order.getCompletedAt())
                .deliveredAt(order.getDeliveredAt())
                .usedParts(parts)
                .usedPartsTotal(partsTotal)
                .agreedTotalCost(agreedTotal)
                .paymentNote(paymentNote)
                .build();
    }

    private RepairOrderDetailDto toRepairDetail(ServiceOrder order) {
        Device device = order.getDevice();
        User client = device.getClient();
        User tech = order.getTechnician();
        OrderStatus status = order.getStatus();

        List<QuoteDto> quotes = quoteRepository.findByOrderIdOrderByCreatedAtDesc(order.getId()).stream()
                .map(q -> new QuoteDto(
                        q.getId(),
                        q.getLaborCost(),
                        q.getPartsCost(),
                        q.getTotalCost(),
                        q.getStatus(),
                        quoteStatusLabel(q.getStatus()),
                        q.getNotes(),
                        q.getClientComment(),
                        q.getCreatedAt(),
                        q.getRespondedAt()
                ))
                .toList();

        List<OrderPartDto> parts = loadOrderParts(order.getId());
        BigDecimal partsTotal = sumParts(parts);

        List<StatusHistoryDto> history = historyRepository.findByOrderIdOrderByChangedAtAsc(order.getId()).stream()
                .map(h -> new StatusHistoryDto(
                        h.getId(),
                        OrderStatusLabels.label(h.getFromStatus()),
                        OrderStatusLabels.label(h.getToStatus()),
                        h.getChangedBy() != null ? h.getChangedBy().getFullName() : "Система",
                        h.getNote(),
                        h.getChangedAt()
                ))
                .toList();

        boolean closed = CLOSED_STATUSES.contains(status);
        boolean overdue = order.getDueDate().isBefore(LocalDate.now()) && !closed;

        return new RepairOrderDetailDto(
                order.getId(),
                device.getSerialNumber(),
                device.getCategory().getName(),
                device.getBrand(),
                device.getModel(),
                client.getFullName(),
                client.getEmail(),
                client.getPhone(),
                order.getReceptionist().getFullName(),
                tech != null ? tech.getId() : null,
                tech != null ? tech.getFullName() : null,
                order.getAccessories(),
                order.getReportedDefect(),
                order.isWarranty(),
                status,
                OrderStatusLabels.label(status),
                order.getDiagnosticNotes(),
                order.getTestResult(),
                testResultLabel(order.getTestResult()),
                order.getTestNotes(),
                order.getProtocolNumber(),
                order.getDueDate(),
                order.getCreatedAt(),
                order.getCompletedAt(),
                order.getDeliveredAt(),
                overdue,
                closed,
                QUOTE_ALLOWED_STATUSES.contains(status),
                status == OrderStatus.APPROVED,
                status == OrderStatus.IN_REPAIR,
                status == OrderStatus.IN_REPAIR,
                status == OrderStatus.READY_FOR_PICKUP,
                RETURN_UNREPAIRED_STATUSES.contains(status),
                partsTotal,
                quotes,
                parts,
                history
        );
    }

    private List<OrderPartDto> loadOrderParts(Long orderId) {
        return orderPartRepository.findByOrderId(orderId).stream()
                .map(op -> new OrderPartDto(
                        op.getId(),
                        op.getPart().getId(),
                        op.getPart().getSku(),
                        op.getPart().getName(),
                        op.getQuantity(),
                        op.getUnitPriceAtUse(),
                        op.getLineTotal().setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    private BigDecimal sumParts(List<OrderPartDto> parts) {
        return parts.stream()
                .map(OrderPartDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private OrderSummaryDto toSummary(ServiceOrder order, LocalDate today) {
        Device device = order.getDevice();
        User tech = order.getTechnician();
        boolean overdue = order.getDueDate().isBefore(today) && !CLOSED_STATUSES.contains(order.getStatus());
        return new OrderSummaryDto(
                order.getId(),
                device.getSerialNumber(),
                device.getCategory().getName(),
                device.getBrand() + " " + device.getModel(),
                device.getClient().getFullName(),
                tech != null ? tech.getFullName() : null,
                order.isWarranty(),
                order.getStatus(),
                OrderStatusLabels.label(order.getStatus()),
                order.getDueDate(),
                order.getCreatedAt(),
                overdue
        );
    }

    private ServiceOrder findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Сервизната заявка не е намерена."));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
    }

    private void verifyTechnicianAccess(ServiceOrder order, PtiUserDetails actor) {
        if (actor.getRole() == Role.ADMIN) {
            return;
        }
        if (order.getTechnician() == null || !order.getTechnician().getId().equals(actor.getId())) {
            throw new BusinessException("Нямате достъп до тази заявка — тя не е назначена на вас.");
        }
    }

    private void verifyClientOwnership(ServiceOrder order, Long clientId) {
        if (!order.getDevice().getClient().getId().equals(clientId)) {
            throw new BusinessException("Нямате достъп до тази сервизна заявка.");
        }
    }

    private String ensureProtocolNumber(ServiceOrder order) {
        if (order.getProtocolNumber() != null) {
            return order.getProtocolNumber();
        }
        String number = String.format("PTI-%d-%05d", LocalDate.now().getYear(), order.getId());
        order.setProtocolNumber(number);
        return number;
    }

    private String buildQuoteNotes(String userNotes, String strategyNote) {
        String clean = normalizeOptional(userNotes);
        if (clean == null) {
            return strategyNote;
        }
        return clean + "\n(" + strategyNote + ")";
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String quoteStatusLabel(QuoteStatus status) {
        if (status == null) {
            return "—";
        }
        return switch (status) {
            case PENDING -> "Очаква отговор";
            case APPROVED -> "Потвърдена";
            case REJECTED -> "Отказана";
        };
    }

    private String testResultLabel(TestResult result) {
        if (result == null) {
            return "—";
        }
        return switch (result) {
            case PASSED -> "Успешен";
            case FAILED -> "Неуспешен";
        };
    }
}