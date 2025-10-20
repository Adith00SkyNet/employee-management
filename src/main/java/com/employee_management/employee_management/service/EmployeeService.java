package com.employee_management.employee_management.service;

import com.employee_management.employee_management.dto.EmployeeDTO;
import com.employee_management.employee_management.entity.Department;
import com.employee_management.employee_management.entity.Employee;
import com.employee_management.employee_management.exception.ResourceNotFoundException;
import com.employee_management.employee_management.repository.DepartmentRepository;
import com.employee_management.employee_management.repository.EmployeeRepository;
import com.employee_management.employee_management.util.PagedResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // Create new employee
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        if (dto.getName() == null || dto.getRole() == null) {
            throw new IllegalArgumentException("Name and Role are required!");
        }

        Employee employee = Employee.builder()
                .name(dto.getName())
                .dateOfBirth(dto.getDateOfBirth())
                .salary(dto.getSalary())
                .role(dto.getRole())
                .build();

        if (dto.getDepartment_id() != null) {
            Department department = departmentRepository.findById(dto.getDepartment_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Department Not Found"));
            employee.setDepartment(department);
        }

        if (dto.getManager_id() != null) {
            Employee manager = employeeRepository.findById(dto.getManager_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager Not Found"));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);
        dto.setId(saved.getId());
        return dto;
    }

    // Update existing employee
    public EmployeeDTO updateEmployee(Integer id, EmployeeDTO dto) {
        log.info("Updating employee ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee Not Found"));

        if (dto.getName() != null) employee.setName(dto.getName());
        if (dto.getDateOfBirth() != null) employee.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getSalary() != null) employee.setSalary(dto.getSalary());
        if (dto.getRole() != null) employee.setRole(dto.getRole());

        if (dto.getDepartment_id() != null) {
            Department department = departmentRepository.findById(dto.getDepartment_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Department Not Found"));
            employee.setDepartment(department);
        }

        if (dto.getManager_id() != null) {
            Employee manager = employeeRepository.findById(dto.getManager_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager Not Found"));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);
        return mapToDTO(saved);
    }

    // Get employee by ID
    public EmployeeDTO findEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with id: " + id));
        return mapToDTO(employee);
    }

    // Get paginated employees
    public PagedResponse<EmployeeDTO> findEmployee(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        var paged = employeeRepository.findAll(pageable);

        List<EmployeeDTO> dtos = paged.getContent()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return new PagedResponse<>(dtos, page, paged.getTotalPages(), (int) paged.getTotalElements());
    }

    // Delete employee
    public void deleteEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with id: " + id));

        // Remove as department head if assigned
        List<Department> departments = departmentRepository.findByHeadId(employee.getId());
        for (Department d : departments) {
            d.setHead(null);
            departmentRepository.save(d);
        }

        employeeRepository.delete(employee);
    }

    // Get only employee names and IDs
    public List<EmployeeDTO> getEmployeeNamesAndIds() {
        return employeeRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Helper to map entity to DTO
    private EmployeeDTO mapToDTO(Employee e) {
        return EmployeeDTO.builder()
                .id(e.getId())
                .name(e.getName())
                .dateOfBirth(e.getDateOfBirth())
                .salary(e.getSalary())
                .role(e.getRole())
                .department_id(e.getDepartment() != null ? e.getDepartment().getId() : null)
                .manager_id(e.getManager() != null ? e.getManager().getId() : null)
                .department(e.getDepartment())
                .build();
    }
}
