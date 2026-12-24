package com.mr2k.employee.controller;

import com.mr2k.employee.dto.EmployeeRequest;
import com.mr2k.employee.dto.EmployeeResponse;
import com.mr2k.employee.dto.PageResponse;
import com.mr2k.employee.entity.EmployeeStatus;
import com.mr2k.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse response = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public PageResponse<EmployeeResponse> getAll(
            @RequestParam(name = "status", required = false) EmployeeStatus status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.getAll(status, pageable);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @GetMapping("/search")
    public PageResponse<EmployeeResponse> searchByName(
            @RequestParam("name") String name,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.searchByName(name, pageable);
    }

    @GetMapping("/department/{department}")
    public PageResponse<EmployeeResponse> getByDepartment(
            @PathVariable("department") String department,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.getByDepartment(department, pageable);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable("id") Long id,
                                   @Valid @RequestBody EmployeeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
