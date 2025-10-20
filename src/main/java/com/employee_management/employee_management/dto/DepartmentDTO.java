package com.employee_management.employee_management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepartmentDTO {
    private Integer id;

    private String name;
    @JsonProperty("creationDate")
    private LocalDate creationDate;
    @JsonProperty("headId")
    private Integer headId;
    private List<EmployeeDTO> employees;
}
