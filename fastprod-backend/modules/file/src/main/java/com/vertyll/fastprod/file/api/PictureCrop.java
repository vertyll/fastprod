package com.vertyll.fastprod.file.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/** The part of a picture to keep, in the picture's own pixels. */
public record PictureCrop(
    @NotNull(message = INVALID) @PositiveOrZero(message = INVALID) Integer x,
    @NotNull(message = INVALID) @PositiveOrZero(message = INVALID) Integer y,
    @NotNull(message = INVALID) @Positive(message = INVALID) Integer width,
    @NotNull(message = INVALID) @Positive(message = INVALID) Integer height
) {
    private static final String INVALID = "validation.invalid";
}
