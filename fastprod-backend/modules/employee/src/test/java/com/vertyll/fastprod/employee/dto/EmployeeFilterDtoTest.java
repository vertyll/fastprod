package com.vertyll.fastprod.employee.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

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
        EmployeeFilterDto filter = new EmployeeFilterDto(20, 10, "-email", null, null, null, null, null, null);

        assertEquals(20, filter.toPageable().getOffset());
        assertEquals(10, filter.toPageable().getPageSize());
        assertEquals(Sort.Direction.DESC, filter.toPageable().getSort().iterator().next().getDirection());
    }
}
