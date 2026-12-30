package com.vertyll.fastprod.employee.dto;

import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.BindParam;

import com.vertyll.fastprod.sharedinfrastructure.paging.PageCursor;
import com.vertyll.fastprod.sharedinfrastructure.paging.PageQuery;
import com.vertyll.fastprod.sharedinfrastructure.paging.PageRequest;

import io.swagger.v3.oas.annotations.Parameter;

public record EmployeeFilterDto(
    @Nullable PageCursor cursor,
    @Nullable @Min(value = 1, message = "validation.page.limitMin") @Max(
        value = PageQuery.MAX_LIMIT,
        message = "validation.page.limitMax"
    ) Integer limit,
    @Nullable String sort,
    @BindParam("first_name") @Parameter(name = "first_name") @Nullable String firstName,
    @BindParam("last_name") @Parameter(name = "last_name") @Nullable String lastName,
    @Nullable String email,
    @BindParam("is_verified") @Parameter(name = "is_verified") @Nullable Boolean isVerified,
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

    public PageRequest toPageRequest(boolean counted) {
        return new PageQuery(cursor, limit, sort).toPageRequest(counted, SORTABLE);
    }
}
