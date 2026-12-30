package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PageQueryTest {

    private static final Set<String> SORTABLE = Set.of("lastName", "email");

    @Test
    void aQueryWithNothingSetReadsTheFirstEntriesById() {
        PageRequest page = new PageQuery(null, null, null).toPageRequest(false, SORTABLE);

        assertThat(page.from()).isEqualTo(PageCursor.FIRST);
        assertThat(page.limit()).isEqualTo(10);
        assertThat(page.sort()).isEqualTo(Sort.by("id"));
    }

    @Test
    void theOrderFollowsTheFieldsAndEndsInTheId() {
        PageRequest page = new PageQuery(null, 5, "-last_name, email").toPageRequest(false, SORTABLE);

        assertThat(page.sort())
            .isEqualTo(Sort.by(Sort.Order.desc("lastName"), Sort.Order.asc("email"), Sort.Order.asc("id")));
    }

    @Test
    void aFieldOneMayNotSortByIsRefused() {
        PageQuery query = new PageQuery(null, 5, "password");

        assertThatExceptionOfType(ApiException.class).isThrownBy(() -> query.toPageRequest(false, SORTABLE))
            .withMessage("validation.invalid");
    }
}
