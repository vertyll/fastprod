package com.vertyll.fastprod.sharedinfrastructure.enums;

import java.util.Arrays;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonValue;

/** A language FastProd speaks, by its language tag. */
public enum Language {
    PL("pl"),
    EN("en");

    public static final Language DEFAULT = PL;

    private final String code;

    Language(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    public static Optional<Language> fromCode(@Nullable String code) {
        return Arrays.stream(values()).filter(language -> language.code.equals(code)).findFirst();
    }
}
