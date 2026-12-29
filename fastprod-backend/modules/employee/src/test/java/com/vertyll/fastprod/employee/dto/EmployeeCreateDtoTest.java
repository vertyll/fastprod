package com.vertyll.fastprod.employee.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeCreateDtoTest {

    @Test
    void theSpacesAroundATextAreNotKeptButThoseOfAPasswordAre() {
        EmployeeCreateDto employee =
                new EmployeeCreateDto(" Test ", "User 1 ", " test.user1@example.com", " a password ", null);

        assertEquals("Test", employee.firstName());
        assertEquals("User 1", employee.lastName());
        assertEquals("test.user1@example.com", employee.email());
        assertEquals(" a password ", employee.password());
    }
}
