package com.vertyll.fastprod.sharedinfrastructure.response;

import java.util.List;

import org.springframework.data.domain.Page;

/** A page of a list that can grow. */
public record PageResponse<T>(List<T> items, PaginationMeta pagination) {

    public PageResponse {
        items = List.copyOf(items);
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), PaginationMeta.of(page));
    }
}
