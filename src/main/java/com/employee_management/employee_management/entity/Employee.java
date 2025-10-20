package com.employee_management.employee_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "employee_seq")
    @SequenceGenerator(
            name = "employee_seq",
            sequenceName = "employee_sequence",
            initialValue = 1000,
            allocationSize = 1
    )    private Integer id;
    @Column(nullable = false)
    private String name;
    private LocalDate dateOfBirth;
    private Integer  salary;
    private String role;
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne
    @JoinColumn(name = "manager_id")
    private Employee manager;
}

