package com.vertyll.fastprod.employee.dto;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.vertyll.fastprod.sharedinfrastructure.enums.RoleType;

public record EmployeeResponseDto(
    Long id,
    String firstName,
    String lastName,
    String email,
    Set<RoleType> roles,
    boolean isVerified,
    @Nullable String pictureUrl
) {
}
