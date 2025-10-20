package com.employee_management.employee_management.repository;

import com.employee_management.employee_management.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department,Integer> {
    Optional<Department> findByName(String name);
    List<Department> findByHeadId(Integer headId);


}
