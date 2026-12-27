package com.vertyll.fastprod.sharedinfrastructure.paging;

import org.springframework.data.domain.Sort;

/**
 * The page of a list to read.
 *
 * @param limit
 *     how many entries it has at the most
 * @param sort
 *     an order that ends in a unique field
 */
public record PageRequest(PageCursor from, int limit, Sort sort) {
}
