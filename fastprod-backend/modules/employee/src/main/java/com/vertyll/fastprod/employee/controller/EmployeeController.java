package com.vertyll.fastprod.employee.controller;

import jakarta.validation.Valid;

import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.fastprod.employee.dto.EmployeeCreateDto;
import com.vertyll.fastprod.employee.dto.EmployeeFilterDto;
import com.vertyll.fastprod.employee.dto.EmployeeResponseDto;
import com.vertyll.fastprod.employee.dto.EmployeeUpdateDto;
import com.vertyll.fastprod.employee.service.EmployeeService;
import com.vertyll.fastprod.sharedinfrastructure.paging.CursorPage;
import com.vertyll.fastprod.sharedinfrastructure.paging.RequestAddress;
import com.vertyll.fastprod.sharedinfrastructure.paging.TotalCount;
import com.vertyll.fastprod.sharedinfrastructure.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management APIs")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final RequestAddress address;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new employee")
    @ApiResponse(
        responseCode = "201",
        description = "Created",
        useReturnTypeSchema = true,
        headers = {
            @Header(name = HttpHeaders.LOCATION, ref = "#/components/headers/Location")
        }
    )
    @ApiResponse(responseCode = "502", description = "Keycloak did not answer.")
    public ResponseEntity<EmployeeResponseDto> createEmployee(@RequestBody @Valid EmployeeCreateDto dto) {
        EmployeeResponseDto employee = employeeService.createEmployee(dto);
        return ResponseEntity.created(address.of(employee.id())).body(employee);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update existing employee")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "502", description = "Keycloak did not answer.")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(
        @PathVariable Long id,
        @RequestBody @Valid EmployeeUpdateDto dto
    ) {
        EmployeeResponseDto employee = employeeService.updateEmployee(id, dto);
        return ResponseEntity.ok(employee);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<EmployeeResponseDto> getEmployee(@PathVariable Long id) {
        EmployeeResponseDto employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Get all employees with pagination and filters")
    public ResponseEntity<PageResponse<EmployeeResponseDto>> getAllEmployees(
        @Valid @ParameterObject @ModelAttribute EmployeeFilterDto filterDto,
        @RequestHeader(name = TotalCount.PREFER, required = false) @Nullable String prefer
    ) {
        CursorPage<EmployeeResponseDto> employees =
                employeeService.getAllEmployees(filterDto, TotalCount.isAskedForBy(prefer));
        return ResponseEntity.ok(PageResponse.from(employees));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete employee")
    @ApiResponse(responseCode = "204", description = "No Content")
    @ApiResponse(responseCode = "502", description = "Keycloak did not answer.")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
