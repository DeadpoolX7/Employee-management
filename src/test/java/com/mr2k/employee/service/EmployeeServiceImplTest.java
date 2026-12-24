package com.mr2k.employee.service;

import com.mr2k.employee.dto.EmployeeRequest;
import com.mr2k.employee.dto.EmployeeResponse;
import com.mr2k.employee.entity.Employee;
import com.mr2k.employee.entity.EmployeeStatus;
import com.mr2k.employee.exception.DuplicateEmailException;
import com.mr2k.employee.exception.EmployeeNotFoundException;
import com.mr2k.employee.exception.InvalidRequestException;
import com.mr2k.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeServiceImpl service;

    private final EmployeeRequest request = new EmployeeRequest(
            "Asha Roy", "Asha.Roy@Example.com", "9876543210", "Engineering", "Developer",
            new BigDecimal("50000.00"), LocalDate.of(2026, 1, 15), EmployeeStatus.ACTIVE);

    @Test
    void createNormalizesEmailAndSaves() {
        when(repository.saveAndFlush(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = service.create(request);

        assertEquals("asha.roy@example.com", response.email());
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("asha.roy@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.create(request));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsEmailOwnedByAnotherEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Employee()));
        when(repository.existsByEmailIgnoreCaseAndIdNot("asha.roy@example.com", 1L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.update(1L, request));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deleteFailsWhenEmployeeDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).delete(any(Employee.class));
    }

    @Test
    void getAllRejectsUnknownSortField() {
        PageRequest pageable = PageRequest.of(0, 10, Sort.by("password"));

        assertThrows(InvalidRequestException.class, () -> service.getAll(null, pageable));
    }
}
