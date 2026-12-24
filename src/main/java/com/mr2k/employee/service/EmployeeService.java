package com.mr2k.employee.service;

import com.mr2k.employee.dto.EmployeeRequest;
import com.mr2k.employee.dto.EmployeeResponse;
import com.mr2k.employee.dto.PageResponse;
import com.mr2k.employee.entity.EmployeeStatus;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    EmployeeResponse create(EmployeeRequest request);

    EmployeeResponse getById(Long id);

    PageResponse<EmployeeResponse> getAll(EmployeeStatus status, Pageable pageable);

    PageResponse<EmployeeResponse> searchByName(String name, Pageable pageable);

    PageResponse<EmployeeResponse> getByDepartment(String department, Pageable pageable);

    EmployeeResponse update(Long id, EmployeeRequest request);

    void delete(Long id);
}
