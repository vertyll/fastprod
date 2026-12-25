package com.vertyll.fastprod.translation;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

/** A text in each language; an empty one is missing, and readers see its key until somebody fills it in. */
public record LocalizedText(
    @NotNull(
        message = "validation.translation.required"
    ) @Size(max = MAX_LENGTH, message = "validation.translation.tooLong") String pl,
    @NotNull(
        message = "validation.translation.required"
    ) @Size(max = MAX_LENGTH, message = "validation.translation.tooLong") String en
) {

    static final int MAX_LENGTH = 2000;

    public String in(Language language) {
        return switch (language) {
            case PL -> pl;
            case EN -> en;
        };
    }

    boolean has(Language language) {
        return !in(language).isBlank();
    }

    /** The code fills in the same ones whatever the language, so those of both are known in each. */
    Set<String> placeholders() {
        return Arrays.stream(Language.values())
            .flatMap(language -> IcuMessages.placeholders(in(language)).stream())
            .collect(Collectors.toUnmodifiableSet());
    }

    LocalizedText replacingDefaults(LocalizedText oldDefaults, LocalizedText newDefaults) {
        return new LocalizedText(
            pl.equals(oldDefaults.pl) ? newDefaults.pl : pl,
            en.equals(oldDefaults.en) ? newDefaults.en : en
        );
    }
}
