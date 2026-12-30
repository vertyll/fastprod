package com.vertyll.fastprod.employee.service;

import jakarta.transaction.Transactional;

import com.vertyll.fastprod.employee.dto.EmployeeCreateDto;
import com.vertyll.fastprod.employee.dto.EmployeeFilterDto;
import com.vertyll.fastprod.employee.dto.EmployeeResponseDto;
import com.vertyll.fastprod.employee.dto.EmployeeUpdateDto;
import com.vertyll.fastprod.sharedinfrastructure.paging.CursorPage;

public interface EmployeeService {
    @Transactional
    EmployeeResponseDto createEmployee(EmployeeCreateDto dto);

    @Transactional
    EmployeeResponseDto updateEmployee(Long id, EmployeeUpdateDto dto);

    EmployeeResponseDto getEmployeeById(Long id);

    CursorPage<EmployeeResponseDto> getAllEmployees(EmployeeFilterDto filterDto, boolean counted);

    @Transactional
    void deleteEmployee(Long id);
}
