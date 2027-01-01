package com.pti.pti_service.service;

import com.pti.pti_service.dao.DeviceCategoryRepository;
import com.pti.pti_service.dao.DeviceRepository;
import com.pti.pti_service.dao.OrderStatusHistoryRepository;
import com.pti.pti_service.dao.ServiceOrderRepository;
import com.pti.pti_service.dao.UserRepository;
import com.pti.pti_service.dto.CreatedOrderInfo;
import com.pti.pti_service.dto.DeviceLookupResult;
import com.pti.pti_service.dto.OrderDetailDto;
import com.pti.pti_service.dto.OrderStatusLabels;
import com.pti.pti_service.dto.OrderSummaryDto;
import com.pti.pti_service.dto.ServiceOrderIntakeForm;
import com.pti.pti_service.dto.StatusHistoryDto;
import com.pti.pti_service.dto.TechnicianOptionDto;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Device;
import com.pti.pti_service.model.DeviceCategory;
import com.pti.pti_service.model.OrderStatus;
import com.pti.pti_service.model.OrderStatusHistory;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.ServiceOrder;
import com.pti.pti_service.model.User;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceOrderService {

    private static final Logger log = LogManager.getLogger(ServiceOrderService.class);
    private static final Set<OrderStatus> CLOSED_STATUSES = EnumSet.of(
            OrderStatus.DELIVERED,
            OrderStatus.RETURNED_UNREPAIRED
    );

    private final DeviceRepository deviceRepository;
    private final DeviceCategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ServiceOrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    public ServiceOrderService(
            DeviceRepository deviceRepository,
            DeviceCategoryRepository categoryRepository,
            UserRepository userRepository,
            ServiceOrderRepository orderRepository,
            OrderStatusHistoryRepository historyRepository
    ) {
        this.deviceRepository = deviceRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public Optional<DeviceLookupResult> lookupDeviceBySerial(String rawSerial) {
        String serial = normalizeSerial(rawSerial);
        if (serial.isEmpty()) {
            return Optional.empty();
        }
        return deviceRepository.findBySerialNumberIgnoreCase(serial)
                .map(device -> new DeviceLookupResult(
                        device.getId(),
                        device.getSerialNumber(),
                        device.getCategory().getId(),
                        device.getCategory().getName(),
                        device.getBrand(),
                        device.getModel(),
                        device.getClient().getId(),
                        device.getClient().getFullName(),
                        orderRepository.countByDeviceId(device.getId())
                ));
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getAllOrders() {
        LocalDate today = LocalDate.now();
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(order -> toSummary(order, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailDto getOrderDetail(Long orderId) {
        ServiceOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Сервизната заявка не е намерена."));

        Device device = order.getDevice();
        User client = device.getClient();
        User tech = order.getTechnician();
        List<StatusHistoryDto> history = historyRepository.findByOrderIdOrderByChangedAtAsc(orderId).stream()
                .map(this::toHistoryDto)
                .toList();

        return new OrderDetailDto(
                order.getId(),
                device.getId(),
                device.getSerialNumber(),
                device.getCategory().getId(),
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
                order.getStatus(),
                OrderStatusLabels.label(order.getStatus()),
                !CLOSED_STATUSES.contains(order.getStatus()),
                order.getDueDate(),
                order.getCreatedAt(),
                isOverdue(order, LocalDate.now()),
                orderRepository.countByDeviceId(device.getId()),
                history
        );
    }

    @Transactional(readOnly = true)
    public List<TechnicianOptionDto> getEnabledTechnicians() {
        return userRepository.findByRoleOrderByFullNameAsc(Role.TECHNICIAN).stream()
                .filter(User::isEnabled)
                .map(this::toTechnicianOption)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TechnicianOptionDto> getEligibleTechniciansForCategory(Long categoryId) {
        return userRepository.findEnabledByRoleAndCategory(Role.TECHNICIAN, categoryId).stream()
                .map(this::toTechnicianOption)
                .toList();
    }

    @Transactional
    public CreatedOrderInfo createOrder(ServiceOrderIntakeForm form, Long receptionistId) {
        User receptionist = userRepository.findById(receptionistId)
                .orElseThrow(() -> new BusinessException("Приемчикът не е намерен."));

        String serial = normalizeSerial(form.getSerialNumber());
        if (serial.isEmpty()) {
            throw new BusinessException("Серийният номер не може да бъде празен.");
        }

        Optional<Device> existingOpt = deviceRepository.findBySerialNumberIgnoreCase(serial);
        boolean repeatDevice = existingOpt.isPresent();
        long previousCount = 0L;
        Device device;

        if (repeatDevice) {
            device = existingOpt.get();
            previousCount = orderRepository.countByDeviceId(device.getId());
        } else {
            DeviceCategory category = categoryRepository.findById(form.getCategoryId())
                    .orElseThrow(() -> new BusinessException("Избраната категория не е намерена."));
            User client = userRepository.findById(form.getClientId())
                    .filter(u -> u.getRole() == Role.CLIENT)
                    .orElseThrow(() -> new BusinessException("Избраният клиент не е валиден."));

            device = new Device();
            device.setCategory(category);
            device.setClient(client);
            device.setBrand(form.getBrand().trim());
            device.setModel(form.getModel().trim());
            device.setSerialNumber(serial);
            device = deviceRepository.save(device);
        }

        User assignedTech = null;
        if (form.getTechnicianId() != null) {
            assignedTech = validateEligibleTechnician(form.getTechnicianId(), device.getCategory().getId());
        }

        ServiceOrder order = new ServiceOrder();
        order.setDevice(device);
        order.setReceptionist(receptionist);
        order.setReportedDefect(form.getReportedDefect().trim());
        order.setAccessories(normalizeOptional(form.getAccessories()));
        order.setWarranty(form.isWarranty());
        order.setDueDate(form.getDueDate());
        order.setStatus(OrderStatus.RECEIVED);
        order = orderRepository.save(order);

        String intakeNote = repeatDevice
                ? "Повторно приемане на устройство (предишни заявки: " + previousCount + ")."
                : "Първоначално приемане на устройство в сервиза.";
        historyRepository.save(new OrderStatusHistory(
                order,
                null,
                OrderStatus.RECEIVED,
                receptionist,
                intakeNote
        ));

        if (assignedTech != null) {
            order.setTechnician(assignedTech);
            order.setStatus(OrderStatus.DIAGNOSING);
            orderRepository.save(order);
            historyRepository.save(new OrderStatusHistory(
                    order,
                    OrderStatus.RECEIVED,
                    OrderStatus.DIAGNOSING,
                    receptionist,
                    "Назначен техник при приемане: " + assignedTech.getFullName()
            ));
        }

        log.info("Order #{} created for serial '{}' (repeat={}, warranty={}, technician={}) by '{}'",
                order.getId(),
                device.getSerialNumber(),
                repeatDevice,
                order.isWarranty(),
                assignedTech != null ? assignedTech.getUsername() : "unassigned",
                receptionist.getUsername());

        return new CreatedOrderInfo(
                order.getId(),
                device.getSerialNumber(),
                repeatDevice,
                previousCount,
                assignedTech != null ? assignedTech.getFullName() : null
        );
    }

    @Transactional
    public void assignTechnician(Long orderId, Long technicianId, Long actorId) {
        if (technicianId == null) {
            throw new BusinessException("Изберете техник.");
        }
        ServiceOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Сервизната заявка не е намерена."));
        if (CLOSED_STATUSES.contains(order.getStatus())) {
            throw new BusinessException("Не може да се назначава техник на приключена заявка.");
        }
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new BusinessException("Потребителят не е намерен."));

        Long categoryId = order.getDevice().getCategory().getId();
        User tech = validateEligibleTechnician(technicianId, categoryId);

        OrderStatus previousStatus = order.getStatus();
        OrderStatus nextStatus = (previousStatus == OrderStatus.RECEIVED)
                ? OrderStatus.DIAGNOSING
                : previousStatus;

        order.setTechnician(tech);
        order.setStatus(nextStatus);
        orderRepository.save(order);

        String note = (previousStatus == OrderStatus.RECEIVED)
                ? "Назначен техник: " + tech.getFullName()
                : "Променен техник: " + tech.getFullName();
        historyRepository.save(new OrderStatusHistory(
                order,
                previousStatus,
                nextStatus,
                actor,
                note
        ));

        log.info("Order #{} assigned to technician '{}' ({} -> {}) by '{}'",
                order.getId(), tech.getUsername(), previousStatus, nextStatus, actor.getUsername());
    }

    private User validateEligibleTechnician(Long technicianId, Long categoryId) {
        User tech = userRepository.findById(technicianId)
                .orElseThrow(() -> new BusinessException("Избраният техник не е намерен."));
        if (tech.getRole() != Role.TECHNICIAN || !tech.isEnabled()) {
            throw new BusinessException("Може да се назначава само активен техник.");
        }
        boolean hasSpecialization = tech.getSpecializations().stream()
                .anyMatch(cat -> cat.getId().equals(categoryId));
        if (!hasSpecialization) {
            throw new BusinessException(
                    "Техникът " + tech.getFullName() + " няма специализация за тази категория устройства."
            );
        }
        return tech;
    }

    private OrderSummaryDto toSummary(ServiceOrder order, LocalDate today) {
        Device device = order.getDevice();
        User tech = order.getTechnician();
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
                isOverdue(order, today)
        );
    }

    private StatusHistoryDto toHistoryDto(OrderStatusHistory item) {
        return new StatusHistoryDto(
                item.getId(),
                OrderStatusLabels.label(item.getFromStatus()),
                OrderStatusLabels.label(item.getToStatus()),
                item.getChangedBy() != null ? item.getChangedBy().getFullName() : "Система",
                item.getNote(),
                item.getChangedAt()
        );
    }

    private TechnicianOptionDto toTechnicianOption(User tech) {
        Set<Long> categoryIds = tech.getSpecializations().stream()
                .map(DeviceCategory::getId)
                .collect(Collectors.toSet());
        List<String> categoryNames = tech.getSpecializations().stream()
                .map(DeviceCategory::getName)
                .sorted(Comparator.naturalOrder())
                .toList();
        return new TechnicianOptionDto(tech.getId(), tech.getFullName(), categoryIds, categoryNames);
    }

    private boolean isOverdue(ServiceOrder order, LocalDate today) {
        return order.getDueDate().isBefore(today) && !CLOSED_STATUSES.contains(order.getStatus());
    }

    private String normalizeSerial(String serial) {
        if (serial == null) {
            return "";
        }
        return serial.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}