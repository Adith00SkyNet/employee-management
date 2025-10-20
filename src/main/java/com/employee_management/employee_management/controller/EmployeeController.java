package com.employee_management.employee_management.controller;

import com.employee_management.employee_management.dto.EmployeeDTO;
import com.employee_management.employee_management.service.EmployeeService;
import com.employee_management.employee_management.util.PagedResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;
    @PostMapping
    public EmployeeDTO createEmployee(@RequestBody EmployeeDTO dto) {
        System.out.println("Controller received DTO: " + dto);
        return employeeService.createEmployee(dto);
    }
    @PutMapping("/{id}")
    public EmployeeDTO updateEmployee(@PathVariable Integer id, @RequestBody EmployeeDTO dto) {
        return employeeService.updateEmployee(id, dto);
    }
    @GetMapping("/{id}")
    public EmployeeDTO findEmployee (@PathVariable Integer id) {
        return employeeService.findEmployee(id);
    }
    @GetMapping("/paged")
    public PagedResponse<EmployeeDTO> getAllEmployees(@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "20") Integer size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "false") boolean lookup) {
        {
            var paged = employeeService.findEmployee(page, size);
            if (lookup){
                paged.getItems().forEach( e -> {
                    e.setDateOfBirth(null);
                    e.setSalary(null);
                    e.setRole(null);
                    e.setDepartment_id(null);
                    e.setManager_id(null);
                });
            }
            return paged;
        }

    }
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Integer id) {
        employeeService.deleteEmployee(id);
        return "Employee deleted successfully";
    }

    @PutMapping("/{id}/department/{deptId}")
    public EmployeeDTO moveEmployeeToDepartment(@PathVariable Integer id, @PathVariable Integer deptId) {
        var dto = employeeService.findEmployee(id);
        dto.setDepartment_id(deptId);
        return employeeService.updateEmployee(id, dto);
    }
    @GetMapping("/employees")
    public List<EmployeeDTO> getEmployees(@RequestParam(defaultValue = "false") boolean lookup,
                                          Pageable pageable) {
        if (lookup) {
            return employeeService.getEmployeeNamesAndIds();
        } else {
            return employeeService.getEmployeeNamesAndIds();
        }
    }

}
