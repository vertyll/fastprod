package com.vertyll.fastprod.employee.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import com.vertyll.fastprod.sharedinfrastructure.paging.PageCursor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EmployeeFilterDtoTest {

    @Test
    void textFiltersAreTrimmedAndABlankOneIsNoFilter() {
        EmployeeFilterDto filter = new EmployeeFilterDto(null, null, null, " Ada ", "  ", null, null, null, " x ");

        assertEquals("Ada", filter.firstName());
        assertNull(filter.lastName());
        assertNull(filter.email());
        assertEquals("x", filter.q());
    }

    @Test
    void thePageFollowsTheQuery() {
        EmployeeFilterDto filter =
                new EmployeeFilterDto(PageCursor.LAST, 10, "-email", null, null, null, null, null, null);

        assertEquals(PageCursor.LAST, filter.toPageRequest(true).from());
        assertEquals(10, filter.toPageRequest(true).limit());
        assertEquals(Sort.Direction.DESC, filter.toPageRequest(true).sort().iterator().next().getDirection());
    }
}
