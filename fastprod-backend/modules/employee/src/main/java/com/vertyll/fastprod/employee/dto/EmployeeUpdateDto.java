package com.vertyll.fastprod.employee.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import com.vertyll.fastprod.sharedinfrastructure.text.Texts;

public record EmployeeUpdateDto(
    @NotBlank(message = "validation.firstName.required") String firstName,
    @NotBlank(message = "validation.lastName.required") String lastName,
    @NotBlank(message = "validation.email.required") @Email(message = "validation.email.invalid") String email,
    @Nullable @Size(min = 8, message = "validation.password.minLength") String password,
    @Nullable Set<String> roleNames
) {

    public EmployeeUpdateDto {
        firstName = Texts.stripped(firstName);
        lastName = Texts.stripped(lastName);
        email = Texts.stripped(email);
    }
}
