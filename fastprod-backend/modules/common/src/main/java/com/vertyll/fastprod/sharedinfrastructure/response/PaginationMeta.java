package com.vertyll.fastprod.sharedinfrastructure.response;

import org.springframework.data.domain.Page;

/** Where a page stands in the whole list; the first page is 0. */
public record PaginationMeta(long total, int page, int pageSize, int totalPages, boolean hasMore) {

    static PaginationMeta of(Page<?> page) {
        return new PaginationMeta(
            page.getTotalElements(),
            page.getNumber(),
            page.getSize(),
            page.getTotalPages(),
            page.hasNext()
        );
    }
}
