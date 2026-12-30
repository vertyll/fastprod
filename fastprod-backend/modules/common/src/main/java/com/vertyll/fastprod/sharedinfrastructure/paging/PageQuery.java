package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import com.google.common.base.CaseFormat;
import com.google.common.base.Splitter;

/**
 * The part of a list a client asks for, once its limits are checked: from where, none for the start, how many entries
 * to give, and the fields to sort by, separated by commas, each with {@code -} before it to go from the last to the
 * first.
 */
public record PageQuery(@Nullable PageCursor cursor, @Nullable Integer limit, @Nullable String sort) {

    public static final int MAX_LIMIT = 100;

    private static final int USUAL_LIMIT = 10;
    private static final String ID = "id";
    private static final String UNKNOWN_FIELD = "validation.invalid";
    private static final Splitter FIELDS = Splitter.on(',').trimResults().omitEmptyStrings();

    /**
     * The page to read. The order always ends in the id, so entries that are otherwise equal keep their
     * place from page to page.
     *
     * @param counted
     *     whether the client asks how many entries the whole list has
     * @param sortable
     *     the fields a client may sort by, by their names in the code
     * @throws ApiException
     *     {@code validation.invalid} when it asks for another
     */
    public PageRequest toPageRequest(boolean counted, Set<String> sortable) {
        return new PageRequest(
            cursor == null ? PageCursor.FIRST : cursor,
            limit == null ? USUAL_LIMIT : limit,
            counted,
            Sort.by(orders(sortable))
        );
    }

    private List<Sort.Order> orders(Set<String> sortable) {
        List<Sort.Order> orders = new ArrayList<>();
        for (String field : FIELDS.split(sort == null ? "" : sort)) {
            boolean descending = field.startsWith("-");
            String name = descending || field.startsWith("+") ? field.substring(1) : field;
            String property = CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name);
            if (!sortable.contains(property)) {
                throw new ApiException(UNKNOWN_FIELD, HttpStatus.BAD_REQUEST);
            }
            orders.add(descending ? Sort.Order.desc(property) : Sort.Order.asc(property));
        }
        if (orders.stream().noneMatch(order -> ID.equals(order.getProperty()))) {
            orders.add(Sort.Order.asc(ID));
        }
        return orders;
    }
}
