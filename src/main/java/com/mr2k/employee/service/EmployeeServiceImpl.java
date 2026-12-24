package com.mr2k.employee.service;

import com.mr2k.employee.dto.EmployeeRequest;
import com.mr2k.employee.dto.EmployeeResponse;
import com.mr2k.employee.dto.PageResponse;
import com.mr2k.employee.entity.Employee;
import com.mr2k.employee.entity.EmployeeStatus;
import com.mr2k.employee.exception.DuplicateEmailException;
import com.mr2k.employee.exception.EmployeeNotFoundException;
import com.mr2k.employee.exception.InvalidRequestException;
import com.mr2k.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "department", "designation", "salary", "joiningDate", "status");

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        Employee employee = new Employee();
        apply(request, employee);
        return EmployeeResponse.from(repository.saveAndFlush(employee));
    }

    @Override
    public EmployeeResponse getById(Long id) {
        return EmployeeResponse.from(findEmployee(id));
    }

    @Override
    public PageResponse<EmployeeResponse> getAll(EmployeeStatus status, Pageable pageable) {
        validateSort(pageable);
        Page<Employee> employees = status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return toPageResponse(employees);
    }

    @Override
    public PageResponse<EmployeeResponse> searchByName(String name, Pageable pageable) {
        validateSort(pageable);
        if (name.isBlank()) {
            throw new InvalidRequestException("Search name must not be blank");
        }
        return toPageResponse(repository.findByNameContainingIgnoreCase(name.trim(), pageable));
    }

    @Override
    public PageResponse<EmployeeResponse> getByDepartment(String department, Pageable pageable) {
        validateSort(pageable);
        return toPageResponse(repository.findByDepartmentIgnoreCase(department.trim(), pageable));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }
        apply(request, employee);
        return EmployeeResponse.from(repository.saveAndFlush(employee));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(findEmployee(id));
    }

    private Employee findEmployee(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private void apply(EmployeeRequest request, Employee employee) {
        employee.setName(request.name().trim());
        employee.setEmail(normalizeEmail(request.email()));
        employee.setMobileNumber(request.mobileNumber());
        employee.setDepartment(request.department().trim());
        employee.setDesignation(request.designation().trim());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateSort(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new InvalidRequestException("Cannot sort by '" + order.getProperty() + "'");
            }
        });
    }

    private PageResponse<EmployeeResponse> toPageResponse(Page<Employee> employees) {
        return PageResponse.from(employees.map(EmployeeResponse::from));
    }
}
