package com.pti.pti_service.dto;

import com.pti.pti_service.model.Role;
import java.util.List;
import java.util.Set;

public record StaffSummary(
        Long id,
        String username,
        String email,
        String fullName,
        String phone,
        Role role,
        boolean enabled,
        Set<Long> categoryIds,
        List<String> categoryNames
) {}