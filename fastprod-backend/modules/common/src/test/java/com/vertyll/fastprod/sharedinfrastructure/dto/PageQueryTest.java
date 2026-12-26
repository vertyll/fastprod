package com.vertyll.fastprod.sharedinfrastructure.dto;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PageQueryTest {

    private static final Set<String> SORTABLE = Set.of("lastName", "email");

    @Test
    void aQueryWithNothingSetReadsTheFirstEntriesById() {
        Pageable page = new PageQuery(null, null, null).toPageable(SORTABLE);

        assertThat(page.getOffset()).isZero();
        assertThat(page.getPageSize()).isEqualTo(10);
        assertThat(page.getSort()).isEqualTo(Sort.by("id"));
    }

    @Test
    void aPageBeginsAtAnyEntry() {
        Pageable page = new PageQuery(7, 5, null).toPageable(SORTABLE);

        assertThat(page.getOffset()).isEqualTo(7);
        assertThat(page).isEqualTo(new PageQuery(7, 5, null).toPageable(SORTABLE))
            .hasSameHashCodeAs(new PageQuery(7, 5, null).toPageable(SORTABLE))
            .isNotEqualTo(new PageQuery(5, 5, null).toPageable(SORTABLE));
    }

    @Test
    void theOrderFollowsTheFieldsAndEndsInTheId() {
        Pageable page = new PageQuery(0, 5, "-last_name, email").toPageable(SORTABLE);

        assertThat(page.getSort())
            .isEqualTo(Sort.by(Sort.Order.desc("lastName"), Sort.Order.asc("email"), Sort.Order.asc("id")));
    }

    @Test
    void aFieldOneMayNotSortByIsRefused() {
        PageQuery query = new PageQuery(0, 5, "password");

        assertThatExceptionOfType(ApiException.class).isThrownBy(() -> query.toPageable(SORTABLE))
            .withMessage("validation.invalid");
    }
}
