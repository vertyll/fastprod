package com.vertyll.fastprod.translation;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

/** A text in each language; an empty one is missing, and readers see its key until somebody fills it in. */
public record LocalizedText(String pl, String en) {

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
}
