package com.vertyll.fastprod.translation;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;
import com.vertyll.fastprod.translation.TranslationResponse.KeyTranslation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TranslationServiceTest {
    private static final Instant CREATED = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant NOW = Instant.parse("2026-02-01T10:00:00Z");
    private static final String KEY = "greeting";
    private static final String LEGAL_KEY = "legal.terms.p1";
    private static final LocalizedText DEFAULTS = new LocalizedText("Witaj {name}", "Hello {name}");

    @Mock
    private TranslationRepository repository;

    private TranslationService service;

    @BeforeEach
    void aServiceAtAFixedTime() {
        service = new TranslationService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private TranslationEntity stored() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);
        when(repository.findById(KEY)).thenReturn(Optional.of(entity));
        return entity;
    }

    @Test
    void messagesAreGivenInTheLanguageAskedFor() {
        when(repository.findAll()).thenReturn(List.of(new TranslationEntity(KEY, DEFAULTS, CREATED)));

        assertEquals(Map.of(KEY, "Hello {name}"), service.messages("en"));
    }

    @Test
    void aLanguageTheApplicationDoesNotSpeakIsNotFound() {
        ApiException exception = assertThrows(ApiException.class, () -> service.messages("xx"));

        assertEquals(TranslationError.LANGUAGE_NOT_FOUND.key(), exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getErrorCode().status());
    }

    @Test
    void translationsAreListedByKey() {
        when(repository.findAll(Sort.by("key"))).thenReturn(List.of(new TranslationEntity(KEY, DEFAULTS, CREATED)));

        TranslationResponse response = service.findAll().getFirst();

        assertEquals(KEY, response.key());
        assertEquals(
            List.of(
                new KeyTranslation(Language.PL, DEFAULTS.pl(), DEFAULTS.pl(), false, null),
                new KeyTranslation(Language.EN, DEFAULTS.en(), DEFAULTS.en(), false, null)
            ),
            response.translations()
        );
        assertEquals(CREATED, response.updatedAt());
    }

    @Test
    void anEditedMessageIsKeptAndMarkedCustomized() {
        stored();

        TranslationResponse response = service.customize(KEY, "pl", "Cześć {name}");

        assertEquals(
            List.of(
                new KeyTranslation(Language.PL, "Cześć {name}", DEFAULTS.pl(), true, null),
                new KeyTranslation(Language.EN, "Hello {name}", DEFAULTS.en(), false, null)
            ),
            response.translations()
        );
        assertEquals(NOW, response.updatedAt());
    }

    @Test
    void aMessageThatIsNoValidIcuIsRefused() {
        stored();

        ApiException exception = assertThrows(ApiException.class, () -> service.customize(KEY, "pl", "Witaj {name"));

        assertEquals(TranslationError.INVALID_MESSAGE.key(), exception.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getErrorCode().status());
    }

    @Test
    void aPlaceholderTheDefaultDoesNotHaveIsRefused() {
        stored();

        ApiException exception =
                assertThrows(ApiException.class, () -> service.customize(KEY, "en", "Hello {name} {surname}"));

        assertEquals(TranslationError.UNKNOWN_PLACEHOLDERS.key(), exception.getMessage());
    }

    @Test
    void aPluralWithoutEveryFormOfItsLanguageIsRefused() {
        stored();
        String halfInflected = "{name, plural, one {#} other {#}}";

        ApiException exception = assertThrows(ApiException.class, () -> service.customize(KEY, "pl", halfInflected));

        assertEquals(TranslationError.PLURAL_FORMS.key(), exception.getMessage());
        assertEquals(Map.of("language", "pl", "forms", "one, few, many, other"), exception.getArgs());
    }

    @Test
    void aRefusedEditChangesNothing() {
        TranslationEntity entity = stored();

        assertThrows(ApiException.class, () -> service.customize(KEY, "pl", "Witaj {name"));

        assertEquals(DEFAULTS, entity.messages());
        assertFalse(entity.in(Language.PL).isCustomized());
    }

    @Test
    void aMissingTranslationCannotBeEdited() {
        when(repository.findById(KEY)).thenReturn(Optional.empty());

        ApiException exception = assertThrows(ApiException.class, () -> service.customize(KEY, "pl", "Witaj {name}"));

        assertEquals(TranslationError.NOT_FOUND.key(), exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getErrorCode().status());
    }

    @Test
    void aLegalTextIsNeitherEditedNorReset() {
        TranslationEntity terms = new TranslationEntity(LEGAL_KEY, DEFAULTS, CREATED);
        when(repository.findById(LEGAL_KEY)).thenReturn(Optional.of(terms));

        ApiException edit = assertThrows(ApiException.class, () -> service.customize(LEGAL_KEY, "pl", "Cześć {name}"));
        ApiException reset = assertThrows(ApiException.class, () -> service.reset(LEGAL_KEY, "pl"));

        assertEquals(TranslationError.LOCKED.key(), edit.getMessage());
        assertEquals(HttpStatus.CONFLICT, edit.getErrorCode().status());
        assertEquals(TranslationError.LOCKED.key(), reset.getMessage());
        assertEquals(DEFAULTS, terms.messages());
    }

    @Test
    void synchronizingTakesBackAnEarlierEditOfALegalText() {
        TranslationEntity terms = new TranslationEntity(LEGAL_KEY, DEFAULTS, CREATED);
        terms.customize(Language.PL, "Cześć {name}", CREATED);
        when(repository.findAll()).thenReturn(List.of(terms));

        service.synchronize(Map.of(LEGAL_KEY, DEFAULTS));

        assertEquals(DEFAULTS, terms.messages());
        assertFalse(terms.in(Language.PL).isCustomized());
    }

    @Test
    void resettingBringsTheDefaultOfOneLanguageBack() {
        TranslationEntity entity = stored();
        service.customize(KEY, "pl", "Cześć {name}");
        service.customize(KEY, "en", "Hi {name}");

        service.reset(KEY, "pl");

        assertEquals(new LocalizedText("Witaj {name}", "Hi {name}"), entity.messages());
        assertFalse(polish(TranslationResponse.of(entity)).customized());
        assertTrue(entity.in(Language.EN).isCustomized());
        assertEquals(NOW, entity.getUpdatedAt());
    }

    @Test
    void synchronizingAddsWhatIsNew() {
        when(repository.findAll()).thenReturn(List.of());
        ArgumentCaptor<TranslationEntity> saved = ArgumentCaptor.captor();

        service.synchronize(Map.of(KEY, DEFAULTS));

        verify(repository).save(saved.capture());
        assertEquals(KEY, saved.getValue().getKey());
        assertEquals(NOW, saved.getValue().getUpdatedAt());
    }

    @Test
    void synchronizingDeletesWhatTheCatalogueNoLongerHas() {
        TranslationEntity retired = new TranslationEntity("retired", DEFAULTS, CREATED);
        when(repository.findAll()).thenReturn(List.of(retired));

        service.synchronize(Map.of());

        ArgumentCaptor<Iterable<TranslationEntity>> deleted = ArgumentCaptor.captor();
        verify(repository).deleteAll(deleted.capture());
        List<TranslationEntity> entities = new ArrayList<>();
        deleted.getValue().forEach(entities::add);
        assertEquals(List.of(retired), entities);
    }

    @Test
    void synchronizingRefreshesTheDefaultsOfWhatStays() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);
        when(repository.findAll()).thenReturn(List.of(entity));
        LocalizedText newDefaults = new LocalizedText("Dzień dobry {name}", "Good day {name}");

        service.synchronize(Map.of(KEY, newDefaults));

        assertEquals(newDefaults, entity.defaults());
        assertEquals(newDefaults, entity.messages());
        verify(repository, never()).save(any());
    }

    @Test
    void synchronizingKeepsWhatAnAdministratorEdited() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);
        entity.customize(Language.PL, "Cześć {name}", CREATED);
        when(repository.findAll()).thenReturn(List.of(entity));
        LocalizedText newDefaults = new LocalizedText("Dzień dobry {name}", "Good day {name}");

        service.synchronize(Map.of(KEY, newDefaults));

        assertEquals(new LocalizedText("Cześć {name}", "Good day {name}"), entity.messages());
        assertEquals(newDefaults, entity.defaults());
        assertTrue(entity.in(Language.PL).isCustomized());
        assertFalse(entity.in(Language.EN).isCustomized());
    }

    @Test
    void anEditIsOutdatedOnceItsDefaultHasChangedUntilItIsKept() {
        TranslationEntity entity = stored();
        when(repository.findAll()).thenReturn(List.of(entity));
        service.customize(KEY, "pl", "Cześć {name}");

        service.synchronize(Map.of(KEY, new LocalizedText("Dzień dobry {name}", "Good day {name}")));

        assertEquals("Witaj {name}", polish(TranslationResponse.of(entity)).overriddenDefault());
        assertNull(polish(service.customize(KEY, "pl", "Cześć {name}")).overriddenDefault());
        assertTrue(polish(TranslationResponse.of(entity)).customized());
    }

    @Test
    void anEditTheNewDefaultSaysTooIsNoCustomization() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);
        entity.customize(Language.PL, "Cześć {name}", CREATED);
        when(repository.findAll()).thenReturn(List.of(entity));

        service.synchronize(Map.of(KEY, new LocalizedText("Cześć {name}", "Hello {name}")));

        assertFalse(entity.in(Language.PL).isCustomized());
    }

    @Test
    void aTextShippedInOneLanguageIsFilledInAndTheOtherStillFollowsItsDefault() {
        TranslationEntity entity = new TranslationEntity(KEY, new LocalizedText("", "Hi {name}"), CREATED);
        when(repository.findAll()).thenReturn(List.of(entity));
        when(repository.findById(KEY)).thenReturn(Optional.of(entity));
        assertEquals(Map.of(), service.messages("pl"));

        assertEquals(
            TranslationError.UNKNOWN_PLACEHOLDERS.key(),
            assertThrows(ApiException.class, () -> service.customize(KEY, "pl", "Cześć {imie}")).getMessage()
        );
        assertEquals(
            TranslationError.EMPTY_MESSAGE.key(),
            assertThrows(ApiException.class, () -> service.customize(KEY, "pl", " ")).getMessage()
        );
        service.customize(KEY, "pl", "Cześć {name}");
        service.synchronize(Map.of(KEY, new LocalizedText("", "Hello {name}")));

        assertEquals(new LocalizedText("Cześć {name}", "Hello {name}"), entity.messages());
        assertTrue(entity.in(Language.PL).isCustomized());
    }

    @Test
    void anEditEqualToTheDefaultsIsNoCustomization() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);

        entity.customize(Language.PL, DEFAULTS.pl(), NOW);

        assertFalse(entity.in(Language.PL).isCustomized());
    }

    @Test
    void anImportWithAnErrorChangesNothingAndListsWhatIsWrong() throws IOException {
        TranslationEntity entity = catalog();
        MultipartFile file = file(KEY, "Cześć {name}", "Hi {nmae}");

        ApiException exception = assertThrows(ApiException.class, () -> service.importSpreadsheet(file));

        assertEquals(TranslationError.IMPORT_REJECTED.key(), exception.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getErrorCode().status());
        assertEquals(1, exception.getArgs().get("count"));
        assertEquals(
            List.of(
                new RejectedTranslation(
                    2,
                    KEY,
                    "en",
                    TranslationImportCodes.UNKNOWN_PLACEHOLDERS,
                    Map.of("placeholders", "nmae")
                )
            ),
            exception.getArgs().get("rejections")
        );
        assertEquals(DEFAULTS, entity.messages());
    }

    @Test
    void anImportChangesTheTextsThatDiffer() throws IOException {
        TranslationEntity entity = catalog();

        TranslationImportResponse response = service.importSpreadsheet(file(KEY, "Cześć {name}", "Hi {name}"));

        assertEquals(new TranslationImportResponse(1, 0), response);
        assertEquals(new LocalizedText("Cześć {name}", "Hi {name}"), entity.messages());
        assertTrue(entity.in(Language.PL).isCustomized());
    }

    @Test
    void anExportedFileIsImportedWithoutAChange() {
        TranslationEntity entity = catalog();
        when(repository.findAll(Sort.by("key"))).thenReturn(List.of(entity));
        MultipartFile exported = new MockMultipartFile("file", service.exportSpreadsheet());

        assertEquals(new TranslationImportResponse(0, 1), service.importSpreadsheet(exported));
        assertFalse(entity.in(Language.PL).isCustomized());
    }

    private TranslationEntity catalog() {
        TranslationEntity entity = new TranslationEntity(KEY, DEFAULTS, CREATED);
        when(repository.findAll()).thenReturn(List.of(entity));
        return entity;
    }

    private static MultipartFile file(String... row) throws IOException {
        return new MockMultipartFile(
            "file",
            TranslationSpreadsheetTest.sheet(
                new String[] {
                    "key",
                    "pl",
                    "en"
                },
                row
            )
        );
    }

    private static KeyTranslation polish(TranslationResponse response) {
        return response.translations().getFirst();
    }
}
