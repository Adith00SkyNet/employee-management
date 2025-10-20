package com.employee_management.employee_management.dto;

import com.employee_management.employee_management.entity.Department;
import lombok.*;

import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeDTO {
    private Integer id;

    private String name;
    private Integer salary;
    private LocalDate dateOfBirth;
    private String role;
    private Integer department_id;
    private Integer manager_id;
    private  Department department;

}
