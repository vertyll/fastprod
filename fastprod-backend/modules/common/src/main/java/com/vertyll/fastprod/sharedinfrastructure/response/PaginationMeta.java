package com.vertyll.fastprod.sharedinfrastructure.response;

import org.springframework.data.domain.Page;

/** Where a page stands in the whole list: after how many entries it begins, and how many it may have. */
public record PaginationMeta(long total, long offset, int limit) {

    static PaginationMeta of(Page<?> page) {
        return new PaginationMeta(page.getTotalElements(), page.getPageable().getOffset(), page.getSize());
    }
}
