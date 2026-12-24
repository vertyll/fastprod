package com.vertyll.fastprod.user.dto;

import org.jspecify.annotations.Nullable;

/** Who is signed in, if anyone. */
public record SessionResponseDto(@Nullable UserResponseDto user) {
}
