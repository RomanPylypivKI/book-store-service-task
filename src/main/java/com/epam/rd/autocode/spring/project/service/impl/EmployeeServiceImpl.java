package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        return mapToDTO(employeeRepository.findByEmail(email));
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {

        Employee existingEmployee = employeeRepository.findByEmail(email);
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPassword(employee.getPassword());
        existingEmployee.setName(employee.getName());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setBirthDate(employee.getBirthDate());

        return mapToDTO(employeeRepository.save(existingEmployee));
    }

    @Override
    public void deleteEmployeeByEmail(String email) {
        employeeRepository.deleteByEmail(email);
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        return mapToDTO(employeeRepository.save(mapToEntity(employee)));
    }

    private EmployeeDTO mapToDTO(Employee employee){
        return new EmployeeDTO(employee.getEmail(), employee.getPassword(), employee.getName(),
                employee.getPhone(), employee.getBirthDate());
    }

    private Employee mapToEntity(EmployeeDTO employee){
        return new Employee(null, employee.getEmail(), employee.getPassword(), employee.getName(),
                employee.getPhone(), employee.getBirthDate());
    }

}
