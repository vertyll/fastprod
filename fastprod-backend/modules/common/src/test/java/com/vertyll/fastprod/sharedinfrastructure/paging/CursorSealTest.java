package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CursorSealTest {

    private static final PageCursor CURSOR = PageCursor
        .before(Map.of("lastName", "Żółć", "createdAt", LocalDateTime.parse("2026-12-24T10:15:30.123456"), "id", 42L));

    private final CursorSeal seal = new CursorSeal(properties(32));

    @Test
    void opensWhatItSealed() {
        assertThat(seal.open(seal.seal(CURSOR, people("sea", "20")), people("sea", "20"))).isEqualTo(CURSOR);
        assertThat(seal.open(seal.seal(PageCursor.LAST, people("sea", "20")), people("sea", "20")))
            .isEqualTo(PageCursor.LAST);
    }

    @Test
    void doesNotShowWhatIsInside() {
        byte[] text = Base64.getUrlDecoder().decode(seal.seal(CURSOR, people("sea", "20")));

        assertThat(new String(text, StandardCharsets.UTF_8)).doesNotContain("lastName", "Żółć", "2026");
    }

    @Test
    void refusesACursorOfAnotherList() {
        String text = seal.seal(CURSOR, people("sea", "20"));

        assertThatIllegalArgumentException().isThrownBy(() -> seal.open(text, people("mountains", "20")));
        assertThatIllegalArgumentException()
            .isThrownBy(() -> seal.open(text, new MockHttpServletRequest("GET", "/others")));
    }

    @Test
    void thePageMayHaveAnotherSize() {
        assertThat(seal.open(seal.seal(CURSOR, people("sea", "20")), people("sea", "50"))).isEqualTo(CURSOR);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "42",
            "MjAyNi0xMi0yNFQxMDoxNTozMFp8NDI",
            "not base64!"
        }
    )
    void refusesWhatIsNotACursor(String text) {
        assertThatIllegalArgumentException().isThrownBy(() -> seal.open(text, people("sea", "20")));
    }

    @Test
    void needsAKeyOfTheRightLength() {
        PagingProperties shortKey = properties(16);

        assertThatIllegalArgumentException().isThrownBy(() -> new CursorSeal(shortKey));
    }

    @Test
    void aValueItCannotReadBackIsRefused() {
        PageCursor cursor = PageCursor.after(Map.of("verified", true));

        assertThatIllegalArgumentException().isThrownBy(() -> seal.seal(cursor, people("sea", "20")));
    }

    private static MockHttpServletRequest people(String search, String limit) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/people");
        request.setParameter("q", search);
        request.setParameter("limit", limit);
        return request;
    }

    private static PagingProperties properties(int keyBytes) {
        return new PagingProperties(
            Base64.getEncoder().encodeToString(new byte[keyBytes]),
            "https://fastprod.example/api"
        );
    }
}
