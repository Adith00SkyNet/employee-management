package com.employee_management.employee_management.repository;

import com.employee_management.employee_management.entity.Department;
import com.employee_management.employee_management.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Page<Employee> findAll(Pageable pageable);
    Page<Employee> findByDepartment(Department department, Pageable pageable);
    List<Employee> findByDepartment(Department department);
}
