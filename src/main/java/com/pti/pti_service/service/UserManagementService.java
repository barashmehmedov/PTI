package com.pti.pti_service.service;

import com.pti.pti_service.dao.DeviceCategoryRepository;
import com.pti.pti_service.dao.UserRepository;
import com.pti.pti_service.dto.CategoryForm;
import com.pti.pti_service.dto.ClientForm;
import com.pti.pti_service.dto.StaffForm;
import com.pti.pti_service.dto.StaffSummary;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.DeviceCategory;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.User;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {

    private static final Logger log = LogManager.getLogger(UserManagementService.class);

    private final UserRepository userRepository;
    private final DeviceCategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(
            UserRepository userRepository,
            DeviceCategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<StaffSummary> getUsersByRole(Role role) {
        return userRepository.findByRoleOrderByFullNameAsc(role).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceCategory> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public void createStaff(StaffForm form, String actorUsername) {
        if (form.getRole() != Role.RECEPTIONIST && form.getRole() != Role.TECHNICIAN) {
            throw new BusinessException("От тук могат да се създават само приемчици и техници.");
        }

        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        validateUniqueCredentials(username, email);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPhone(normalizeOptional(form.getPhone()));
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(form.getRole());
        user.setEnabled(true);

        if (form.getRole() == Role.TECHNICIAN && !form.getCategoryIds().isEmpty()) {
            user.setSpecializations(new HashSet<>(categoryRepository.findAllById(form.getCategoryIds())));
        }

        userRepository.save(user);
        log.info("Actor '{}' created staff user '{}' with role {} ({} specializations)",
                actorUsername, username, form.getRole(), user.getSpecializations().size());
    }

    @Transactional
    public void registerClient(ClientForm form, String actorUsername) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        validateUniqueCredentials(username, email);

        User client = new User();
        client.setUsername(username);
        client.setEmail(email);
        client.setFullName(form.getFullName().trim());
        client.setPhone(normalizeOptional(form.getPhone()));
        client.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        client.setRole(Role.CLIENT);
        client.setEnabled(true);

        userRepository.save(client);
        log.info("Actor '{}' registered client '{}'", actorUsername, username);
    }

    @Transactional
    public void updateTechnicianSpecializations(Long technicianId, List<Long> categoryIds, String actorUsername) {
        User tech = userRepository.findById(technicianId)
                .orElseThrow(() -> new BusinessException("Техникът не е намерен."));
        if (tech.getRole() != Role.TECHNICIAN) {
            throw new BusinessException("Специализации могат да се задават само на техници.");
        }

        tech.getSpecializations().clear();
        if (categoryIds != null && !categoryIds.isEmpty()) {
            tech.getSpecializations().addAll(categoryRepository.findAllById(categoryIds));
        }

        userRepository.save(tech);
        log.info("Actor '{}' updated specializations for technician '{}' ({} categories)",
                actorUsername, tech.getUsername(), tech.getSpecializations().size());
    }

    @Transactional
    public void toggleUserEnabled(Long userId, Long currentUserId, String actorUsername) {
        if (userId.equals(currentUserId)) {
            throw new BusinessException("Не можете да деактивирате собствения си акаунт.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        log.info("Actor '{}' set enabled={} for user '{}'", actorUsername, user.isEnabled(), user.getUsername());
    }

    @Transactional
    public void createCategory(CategoryForm form, String actorUsername) {
        String name = form.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Категория с име \"" + name + "\" вече съществува.");
        }
        DeviceCategory category = new DeviceCategory(name, normalizeOptional(form.getDescription()));
        categoryRepository.save(category);
        log.info("Actor '{}' created device category '{}'", actorUsername, name);
    }

    private void validateUniqueCredentials(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Потребителското име \"" + username + "\" вече е заето.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Имейл адресът \"" + email + "\" вече е регистриран.");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private StaffSummary toSummary(User user) {
        Set<Long> categoryIds = user.getSpecializations().stream()
                .map(DeviceCategory::getId)
                .collect(Collectors.toSet());
        List<String> categoryNames = user.getSpecializations().stream()
                .map(DeviceCategory::getName)
                .sorted(Comparator.naturalOrder())
                .toList();
        return new StaffSummary(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole(),
                user.isEnabled(),
                categoryIds,
                categoryNames
        );
    }
}