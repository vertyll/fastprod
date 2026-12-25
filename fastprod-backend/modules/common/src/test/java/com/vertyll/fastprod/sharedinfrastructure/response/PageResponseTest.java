package com.vertyll.fastprod.sharedinfrastructure.response;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageResponseTest {
    @Test
    void aPageIsDescribedByItsPosition() {
        PageResponse<String> response = PageResponse.from(new PageImpl<>(List.of("c"), PageRequest.of(1, 2), 3));

        assertEquals(List.of("c"), response.items());
        assertEquals(new PaginationMeta(3, 1, 2, 2, false), response.pagination());
    }

    @Test
    void aPageBeforeTheLastSaysThereIsMore() {
        PageResponse<String> response = PageResponse.from(new PageImpl<>(List.of("a", "b"), PageRequest.of(0, 2), 3));

        assertEquals(new PaginationMeta(3, 0, 2, 2, true), response.pagination());
    }

    @Test
    void theContentDoesNotFollowTheListItCameFrom() {
        List<String> content = new ArrayList<>(List.of("a"));
        PageResponse<String> response = new PageResponse<>(content, new PaginationMeta(1, 0, 10, 1, false));

        content.add("b");

        assertEquals(List.of("a"), response.items());
    }
}
