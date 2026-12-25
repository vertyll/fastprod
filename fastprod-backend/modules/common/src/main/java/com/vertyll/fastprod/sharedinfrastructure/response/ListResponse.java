package com.vertyll.fastprod.sharedinfrastructure.response;

import java.util.List;

/** A whole list, in an object so that a page or a total can be added without breaking a client. */
public record ListResponse<T>(List<T> items) {

    public ListResponse {
        items = List.copyOf(items);
    }
}
