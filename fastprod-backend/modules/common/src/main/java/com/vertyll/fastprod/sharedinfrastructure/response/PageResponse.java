package com.vertyll.fastprod.sharedinfrastructure.response;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.vertyll.fastprod.sharedinfrastructure.paging.CursorPage;
import com.vertyll.fastprod.sharedinfrastructure.paging.PageCursor;
import com.vertyll.fastprod.sharedinfrastructure.paging.TotalCount;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A page of a list that can grow, with a link to each page one can go to from it.
 *
 * @param total
 *     how many entries the whole list has, for who asks for it with {@link TotalCount#PREFER}
 */
public record PageResponse<T>(
    List<T> items,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long total,
    PageCursor self,
    PageCursor first,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable PageCursor prev,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable PageCursor next,
    PageCursor last
) {
    public PageResponse {
        items = List.copyOf(items);
    }

    public static <T> PageResponse<T> from(CursorPage<T> page) {
        return new PageResponse<>(
            page.items(),
            page.total(),
            page.self(),
            PageCursor.FIRST,
            page.prev(),
            page.next(),
            PageCursor.LAST
        );
    }
}
