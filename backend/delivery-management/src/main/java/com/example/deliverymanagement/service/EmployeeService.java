package com.example.deliverymanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.EmployeeRequest;
import com.example.deliverymanagement.dto.EmployeeResponse;
import com.example.deliverymanagement.entity.Employee;
import com.example.deliverymanagement.repository.EmployeeRepository;

@Service
@Transactional
public class EmployeeService {
    private final EmployeeRepository employees;

    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employees.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEmployee(id));
    }

    public EmployeeResponse create(EmployeeRequest request) {
        if (employees.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("Email nhân viên đã tồn tại.");
        }
        Employee employee = new Employee();
        copyRequest(request, employee);
        return toResponse(employees.save(employee));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        if (employees.existsByEmailIgnoreCase(request.email().trim())
                && !employee.getEmail().equalsIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("Email nhân viên đã được sử dụng.");
        }
        copyRequest(request, employee);
        return toResponse(employees.save(employee));
    }

    public void delete(Long id) {
        employees.delete(getEmployee(id));
    }

    private Employee getEmployee(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên có mã " + id + "."));
    }

    private void copyRequest(EmployeeRequest request, Employee employee) {
        employee.setFullName(request.fullName().trim());
        employee.setEmail(request.email().trim());
        employee.setPhone(request.phone().trim());
        employee.setPosition(request.position().trim());
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getFullName(), employee.getEmail(),
                employee.getPhone(), employee.getPosition());
    }
}
