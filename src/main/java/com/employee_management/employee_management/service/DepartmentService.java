package com.employee_management.employee_management.service;

import com.employee_management.employee_management.dto.DepartmentDTO;
import com.employee_management.employee_management.dto.EmployeeDTO;
import com.employee_management.employee_management.entity.Department;
import com.employee_management.employee_management.entity.Employee;
import com.employee_management.employee_management.exception.ResourceNotFoundException;
import com.employee_management.employee_management.repository.DepartmentRepository;
import com.employee_management.employee_management.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Create a new department
    public DepartmentDTO createDepartment(DepartmentDTO departmentDTO) {
        try {
            Department department = new Department();
            department.setName(departmentDTO.getName());
            department.setCreateDate(departmentDTO.getCreationDate());

            if (departmentDTO.getHeadId() != null) {
                Employee head = employeeRepository.findById(departmentDTO.getHeadId())
                        .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
                department.setHead(head);
            }

            Department savedDepartment = departmentRepository.save(department);
            departmentDTO.setId(savedDepartment.getId());

            return DepartmentDTO.builder()
                    .id(savedDepartment.getId())
                    .name(savedDepartment.getName())
                    .creationDate(savedDepartment.getCreateDate())
                    .headId(savedDepartment.getHead() != null ? savedDepartment.getHead().getId() : null)
                    .employees(null)
                    .build();

        } catch (ResourceNotFoundException e) {
            log.error("Cannot create department, head employee not found: {}", departmentDTO.getHeadId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error creating department: {}", departmentDTO, e);
            throw e;
        }
    }

    // Update an existing department
    public DepartmentDTO updateDepartment(Integer id, DepartmentDTO dto) {
        try {
            Department dept = departmentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

            dept.setName(dto.getName());

            if (dto.getHeadId() != null) {
                Employee head = employeeRepository.findById(dto.getHeadId())
                        .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
                dept.setHead(head);
            }

            if (dto.getCreationDate() != null) {
                dept.setCreateDate(dto.getCreationDate());
            } else if (dept.getCreateDate() == null) {
                dept.setCreateDate(LocalDate.now());
            }

            Department savedDepartment = departmentRepository.save(dept);

            return DepartmentDTO.builder()
                    .id(savedDepartment.getId())
                    .name(savedDepartment.getName())
                    .creationDate(savedDepartment.getCreateDate())
                    .headId(savedDepartment.getHead() != null ? savedDepartment.getHead().getId() : null)
                    .build();

        } catch (Exception e) {
            log.error("Error updating department ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    // Get department by ID
    public DepartmentDTO getDepartmentById(Integer id, boolean expand) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(dept.getId());
        dto.setName(dept.getName());
        dto.setCreationDate(dept.getCreateDate());
        dto.setHeadId(dept.getHead() != null ? dept.getHead().getId() : null);

        if (expand) {
            List<EmployeeDTO> employees = employeeRepository.findByDepartment(dept)
                    .stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
            dto.setEmployees(employees);
        }

        return dto;
    }

    // Get all departments
    public List<DepartmentDTO> getAllDepartments(boolean expand) {
        return departmentRepository.findAll().stream().map(dept -> {
            DepartmentDTO dto = new DepartmentDTO();
            dto.setId(dept.getId());
            dto.setName(dept.getName());
            dto.setCreationDate(dept.getCreateDate());
            dto.setHeadId(dept.getHead() != null ? dept.getHead().getId() : null);

            if (expand) {
                List<EmployeeDTO> employees = employeeRepository.findByDepartment(dept)
                        .stream()
                        .map(this::mapToDTO)
                        .collect(Collectors.toList());
                dto.setEmployees(employees);
            }

            return dto;
        }).collect(Collectors.toList());
    }

    // Delete a department
    public String deleteDepartment(Integer id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        List<Employee> employees = employeeRepository.findByDepartment(dept);
        if (!employees.isEmpty()) {
            return "Cannot delete department: Employees are still assigned!";
        }

        departmentRepository.delete(dept);
        return "Department deleted successfully";
    }

    // Map Employee entity to DTO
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
