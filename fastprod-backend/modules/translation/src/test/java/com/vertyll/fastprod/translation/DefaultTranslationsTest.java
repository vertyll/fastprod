package com.vertyll.fastprod.translation;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

import com.ibm.icu.text.MessageFormat;

import tools.jackson.databind.json.JsonMapper;

import static java.util.Objects.requireNonNull;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultTranslationsTest {

    private static final Map<String, LocalizedText> CATALOGUE = DefaultTranslations.load(JsonMapper.builder().build());

    @Test
    void loadsValidIcuWithTheSamePlaceholdersInBothLanguages() {
        assertFalse(CATALOGUE.isEmpty());
        assertTrue(
            CATALOGUE.values()
                .stream()
                .allMatch(text -> IcuMessages.isValid(text.pl()) && IcuMessages.isValid(text.en()))
        );
        List<String> differing = CATALOGUE.entrySet()
            .stream()
            .filter(entry -> entry.getValue().has(Language.PL) && entry.getValue().has(Language.EN))
            .filter(
                entry -> !IcuMessages.placeholders(entry.getValue().pl())
                    .equals(IcuMessages.placeholders(entry.getValue().en()))
            )
            .map(Map.Entry::getKey)
            .toList();
        assertEquals(List.of(), differing);
    }

    @Test
    void aTextNobodyMayChangeIsInEveryLanguage() {
        CATALOGUE.forEach(
            (
                key,
                text
            ) -> assertTrue(!DefaultTranslations.isLocked(key) || (text.has(Language.PL) && text.has(Language.EN)), key)
        );
    }

    @Test
    void formatsPolishPlurals() {
        String pattern = requireNonNull(CATALOGUE.get("translations.count")).pl();
        Locale polish = Locale.forLanguageTag("pl");

        assertEquals("1 tłumaczenie", new MessageFormat(pattern, polish).format(Map.of("count", 1)));
        assertEquals("3 tłumaczenia", new MessageFormat(pattern, polish).format(Map.of("count", 3)));
        assertEquals("5 tłumaczeń", new MessageFormat(pattern, polish).format(Map.of("count", 5)));
    }

    @Test
    void findsPlaceholdersAndRejectsBrokenMessages() {
        assertEquals(Set.of("name", "count"), IcuMessages.placeholders("{name}: {count, plural, other {#}}"));
        assertFalse(IcuMessages.isValid("{count, plural, one {x}"));
    }
}
