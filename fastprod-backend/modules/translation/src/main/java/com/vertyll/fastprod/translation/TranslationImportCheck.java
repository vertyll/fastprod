package com.vertyll.fastprod.translation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.jspecify.annotations.Nullable;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

/**
 * Finds everything that is wrong with the rows of a spreadsheet, so that the file is corrected once, not row by row.
 */
final class TranslationImportCheck {
    private final Map<String, TranslationEntity> current;
    private final Set<String> seen = new HashSet<>();
    private final List<RejectedTranslation> rejections = new ArrayList<>();

    private TranslationImportCheck(Map<String, TranslationEntity> current) {
        this.current = current;
    }

    /** What is wrong with the rows, in their order; nothing, when all of them can be imported into the catalog. */
    static List<RejectedTranslation> rejections(List<TranslationRow> rows, Map<String, TranslationEntity> current) {
        TranslationImportCheck check = new TranslationImportCheck(current);
        rows.forEach(check::add);
        return List.copyOf(check.rejections);
    }

    private void add(TranslationRow row) {
        TranslationEntity translation = current.get(row.key());
        boolean repeated = !seen.add(row.key());
        if (repeated) {
            reject(row, null, TranslationImportCodes.DUPLICATE_KEY, Map.of());
        } else if (translation == null) {
            reject(row, null, TranslationImportCodes.UNKNOWN_KEY, Map.of());
        } else {
            for (Language language : Language.values()) {
                check(row, language, translation);
            }
        }
    }

    private void check(TranslationRow row, Language language, TranslationEntity translation) {
        String message = row.messages().in(language);
        if (message.equals(translation.messages().in(language))) {
            return;
        }
        if (translation.isLocked()) {
            reject(row, language, TranslationImportCodes.LOCKED_KEY, Map.of());
        } else if (message.isBlank()) {
            if (translation.defaults().has(language)) {
                reject(row, language, TranslationImportCodes.EMPTY_MESSAGE, Map.of());
            }
        } else if (message.length() > LocalizedText.MAX_LENGTH) {
            reject(row, language, TranslationImportCodes.TOO_LONG, Map.of("max", LocalizedText.MAX_LENGTH));
        } else if (IcuMessages.isValid(message)) {
            checkArguments(row, language, translation.defaults());
        } else {
            reject(row, language, TranslationImportCodes.INVALID_MESSAGE, Map.of());
        }
    }

    private void checkArguments(TranslationRow row, Language language, LocalizedText defaults) {
        String message = row.messages().in(language);
        Optional<String> forms = IcuMessages.requiredPluralForms(language.code(), message);
        Set<String> unknown = new TreeSet<>(IcuMessages.placeholders(message));
        unknown.removeAll(defaults.placeholders());
        forms.ifPresent(
            required -> reject(row, language, TranslationImportCodes.PLURAL_FORMS, Map.of("forms", required))
        );
        if (!unknown.isEmpty()) {
            reject(
                row,
                language,
                TranslationImportCodes.UNKNOWN_PLACEHOLDERS,
                Map.of("placeholders", String.join(", ", unknown))
            );
        }
    }

    private void reject(TranslationRow row, @Nullable Language language, String code, Map<String, Serializable> args) {
        rejections.add(
            new RejectedTranslation(row.number(), row.key(), language == null ? null : language.code(), code, args)
        );
    }
}
