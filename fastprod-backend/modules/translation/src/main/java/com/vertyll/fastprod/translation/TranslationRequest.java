package com.vertyll.fastprod.translation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TranslationRequest(
    @NotNull(
        message = "validation.translation.required"
    ) @Size(max = LocalizedText.MAX_LENGTH, message = "validation.translation.tooLong") String text
) {
}
