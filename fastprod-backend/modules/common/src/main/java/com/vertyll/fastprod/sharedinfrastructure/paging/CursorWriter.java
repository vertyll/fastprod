package com.vertyll.fastprod.sharedinfrastructure.paging;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/** Writes a cursor as the whole address of the list the request asks for, at the page that starts there. */
@JacksonComponent
@RequiredArgsConstructor
class CursorWriter extends ValueSerializer<PageCursor> {

    private final CursorSeal seal;
    private final PagingProperties properties;
    private final HttpServletRequest request;

    @Override
    public void serialize(PageCursor cursor, JsonGenerator generator, SerializationContext context) {
        UriComponentsBuilder address = UriComponentsBuilder.fromUriString(properties.publicUrl())
            .path(request.getRequestURI())
            .query(request.getQueryString())
            .replaceQueryParam(CursorSeal.CURSOR);
        if (!cursor.equals(PageCursor.FIRST)) {
            address.queryParam(CursorSeal.CURSOR, seal.seal(cursor, request));
        }
        generator.writeString(address.build().toUriString());
    }
}
