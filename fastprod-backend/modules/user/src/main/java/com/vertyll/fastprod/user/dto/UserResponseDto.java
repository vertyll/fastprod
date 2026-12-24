package com.vertyll.fastprod.user.dto;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.vertyll.fastprod.sharedinfrastructure.enums.RoleType;

public record UserResponseDto(
    Long id,
    String firstName,
    String lastName,
    String email,
    Set<RoleType> roles,
    boolean isVerified,
    @Nullable String pictureUrl
) {
}
