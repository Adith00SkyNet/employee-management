package com.employee_management.employee_management.controller;

import com.employee_management.employee_management.dto.DepartmentDTO;
import com.employee_management.employee_management.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;
    @PostMapping
    public DepartmentDTO createDepartment(@RequestBody DepartmentDTO departmentDTO) {
        return departmentService.createDepartment(departmentDTO);
    }
    @PutMapping("/{id}")
    public DepartmentDTO updateDepartment(@PathVariable Integer id, @RequestBody DepartmentDTO departmentDTO) {
        return departmentService.updateDepartment(id, departmentDTO);
    }
    @GetMapping("/{id}")
    public DepartmentDTO getDepartmentById(@PathVariable Integer id, @RequestParam(defaultValue = "true") boolean expand) {
        return departmentService.getDepartmentById(id,expand);
    }
    @GetMapping("/getall")
    public List<DepartmentDTO> getAllDepartments(@RequestParam(defaultValue = "true") boolean expand) {
        return departmentService.getAllDepartments(expand);
    }
    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable Integer id) {
        return departmentService.deleteDepartment(id);
    }

}
