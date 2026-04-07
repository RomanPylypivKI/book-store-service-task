package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PreAuthorize("hasAuthority('employee:read')")
    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployee(){
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getAllEmployees());
    }

    @PreAuthorize("hasAuthority('employee:read')")
    @GetMapping("/{email}")
    public ResponseEntity<EmployeeDTO> getByEmail(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getEmployeeByEmail(email));
    }

    @PreAuthorize("hasAuthority('employee:update')")
    @PutMapping("/{email}")
    public ResponseEntity<EmployeeDTO> updateByEmail(@PathVariable String email, @Valid @RequestBody EmployeeDTO employee){
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.updateEmployeeByEmail(email, employee));
    }

    @PreAuthorize("hasAuthority('employee:delete')")
    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteByEmail(@PathVariable String email){
        employeeService.deleteEmployeeByEmail(email);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('employee:write')")
    @PostMapping
    public ResponseEntity<EmployeeDTO> addEmployee(@Valid @RequestBody EmployeeDTO employee){
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.addEmployee(employee));
    }

}
