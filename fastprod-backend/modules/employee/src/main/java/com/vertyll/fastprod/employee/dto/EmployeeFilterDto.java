package com.vertyll.fastprod.employee.dto;

import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.BindParam;

import com.vertyll.fastprod.sharedinfrastructure.dto.PageQuery;

public record EmployeeFilterDto(
    @Nullable @Min(value = 0, message = "validation.page.offsetMin") Integer offset,
    @Nullable @Min(value = 1, message = "validation.page.limitMin") @Max(
        value = PageQuery.MAX_LIMIT,
        message = "validation.page.limitMax"
    ) Integer limit,
    @Nullable String sort,
    @BindParam("first_name") @Nullable String firstName,
    @BindParam("last_name") @Nullable String lastName,
    @Nullable String email,
    @BindParam("is_verified") @Nullable Boolean isVerified,
    @Nullable String roles,
    @Nullable String q
) {
    private static final Set<String> SORTABLE =
            Set.of("id", "firstName", "lastName", "email", "createdAt", "updatedAt");

    public EmployeeFilterDto {
        firstName = trimOrNull(firstName);
        lastName = trimOrNull(lastName);
        email = trimOrNull(email);
        roles = trimOrNull(roles);
        q = trimOrNull(q);
    }

    private static @Nullable String trimOrNull(@Nullable String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    public Pageable toPageable() {
        return new PageQuery(offset, limit, sort).toPageable(SORTABLE);
    }
}
