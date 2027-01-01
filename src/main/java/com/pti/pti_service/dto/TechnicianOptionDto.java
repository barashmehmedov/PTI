package com.pti.pti_service.dto;

import java.util.List;
import java.util.Set;

public record TechnicianOptionDto(
        Long id,
        String fullName,
        Set<Long> categoryIds,
        List<String> categoryNames
) {}