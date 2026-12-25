package com.vertyll.fastprod.translation;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import lombok.RequiredArgsConstructor;

import static java.util.Objects.requireNonNull;

@Service
@RequiredArgsConstructor
class TranslationService {

    private static final String LANGUAGE = "language";
    static final String TRANSLATION_NOT_FOUND = "errors.translation.notFound";
    static final String TRANSLATION_LOCKED = "errors.translation.locked";
    static final String LANGUAGE_NOT_FOUND = "errors.translation.languageNotFound";
    static final String EMPTY_MESSAGE = "errors.translation.emptyMessage";
    static final String INVALID_MESSAGE = "errors.translation.invalidMessage";
    static final String PLURAL_FORMS = "errors.translation.pluralForms";
    static final String UNKNOWN_PLACEHOLDERS = "errors.translation.unknownPlaceholders";

    private final TranslationRepository repository;
    private final Clock clock;

    @Transactional(readOnly = true)
    Map<String, String> messages(String languageCode) {
        Language language = languageOf(languageCode);
        return repository.findAll()
            .stream()
            .filter(entity -> entity.messages().has(language))
            .collect(
                Collectors.toMap(
                    TranslationEntity::getKey,
                    entity -> entity.messages().in(language),
                    (first, _) -> first,
                    TreeMap::new
                )
            );
    }

    @Transactional(readOnly = true)
    List<TranslationResponse> findAll() {
        return repository.findAll(Sort.by("key")).stream().map(TranslationResponse::of).toList();
    }

    /** Words the text of one language; the wording it has already, given again, is confirmed against a new default. */
    @Transactional
    TranslationResponse customize(String key, String languageCode, String message) {
        TranslationEntity entity = findUnlocked(key);
        Language language = languageOf(languageCode);
        if (message.isBlank()) {
            throw new ApiException(EMPTY_MESSAGE, HttpStatus.BAD_REQUEST, Map.of(LANGUAGE, language.code()));
        }
        if (!IcuMessages.isValid(message)) {
            throw new ApiException(INVALID_MESSAGE, HttpStatus.BAD_REQUEST, Map.of(LANGUAGE, language.code()));
        }
        IcuMessages.requiredPluralForms(language.code(), message).ifPresent(forms -> {
            throw new ApiException(
                PLURAL_FORMS,
                HttpStatus.BAD_REQUEST,
                Map.of(LANGUAGE, language.code(), "forms", forms)
            );
        });
        Set<String> unknown = new TreeSet<>(IcuMessages.placeholders(message));
        unknown.removeAll(entity.defaults().placeholders());
        if (!unknown.isEmpty()) {
            throw new ApiException(
                UNKNOWN_PLACEHOLDERS,
                HttpStatus.BAD_REQUEST,
                Map.of(LANGUAGE, language.code(), "placeholders", String.join(", ", unknown))
            );
        }
        entity.customize(language, message, Instant.now(clock));
        return TranslationResponse.of(entity);
    }

    @Transactional
    TranslationResponse reset(String key, String languageCode) {
        TranslationEntity entity = findUnlocked(key);
        entity.reset(languageOf(languageCode), Instant.now(clock));
        return TranslationResponse.of(entity);
    }

    @Transactional(readOnly = true)
    byte[] exportSpreadsheet() {
        return TranslationSpreadsheet.write(repository.findAll(Sort.by("key")));
    }

    /** Takes the texts of the file, all of them or, when anything in it is wrong, none. */
    @Transactional
    TranslationImportResponse importSpreadsheet(MultipartFile file) {
        List<TranslationRow> rows = TranslationSpreadsheet.read(inputStream(file));
        Map<String, TranslationEntity> current =
                repository.findAll().stream().collect(Collectors.toMap(TranslationEntity::getKey, Function.identity()));
        List<RejectedTranslation> rejections = TranslationImportCheck.rejections(rows, current);
        if (!rejections.isEmpty()) {
            throw new ApiException(
                TranslationImportCodes.REJECTED,
                HttpStatus.BAD_REQUEST,
                Map.of("count", rejections.size(), "rejections", new ArrayList<>(rejections))
            );
        }
        Instant now = Instant.now(clock);
        int updated = 0;
        for (TranslationRow row : rows) {
            TranslationEntity translation = requireNonNull(current.get(row.key()));
            List<Language> changed = Arrays.stream(Language.values())
                .filter(language -> !translation.messages().in(language).equals(row.messages().in(language)))
                .toList();
            changed.forEach(language -> translation.customize(language, row.messages().in(language), now));
            if (!changed.isEmpty()) {
                updated++;
            }
        }
        return new TranslationImportResponse(updated, rows.size() - updated);
    }

    private static InputStream inputStream(MultipartFile file) {
        try {
            return file.getInputStream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Transactional
    void synchronize(Map<String, LocalizedText> defaults) {
        Instant now = Instant.now(clock);
        Map<String, TranslationEntity> existing =
                repository.findAll().stream().collect(Collectors.toMap(TranslationEntity::getKey, Function.identity()));
        defaults.forEach((key, text) -> {
            TranslationEntity entity = existing.remove(key);
            if (entity == null) {
                repository.save(new TranslationEntity(key, text, now));
            } else {
                entity.refreshDefaults(text);
            }
        });
        repository.deleteAll(existing.values());
    }

    private static Language languageOf(String code) {
        return Language.fromCode(code).orElseThrow(() -> new ApiException(LANGUAGE_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private TranslationEntity findUnlocked(String key) {
        TranslationEntity entity = repository.findById(key)
            .orElseThrow(() -> new ApiException(TRANSLATION_NOT_FOUND, HttpStatus.NOT_FOUND));
        if (entity.isLocked()) {
            throw new ApiException(TRANSLATION_LOCKED, HttpStatus.CONFLICT);
        }
        return entity;
    }
}
