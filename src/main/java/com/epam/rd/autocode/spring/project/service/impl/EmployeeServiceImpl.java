package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.mappers.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper mapper;

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(mapper::mapToDTO).toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        return mapper.mapToDTO(employeeRepository.findByEmail(email).orElseThrow(
                () -> new NotFoundException("No employee with this email address was found: " + email)));
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {

        Employee existingEmployee = employeeRepository.findByEmail(email).orElseThrow(
                () -> new NotFoundException("No employee with this email address was found: " + email));
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPassword(employee.getPassword());
        existingEmployee.setName(employee.getName());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setBirthDate(employee.getBirthDate());

        return mapper.mapToDTO(employeeRepository.save(existingEmployee));
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email) {
        employeeRepository.deleteByEmail(email).orElseThrow(
                () -> new NotFoundException("No employee with this email address was found: " + email));
    }

    @Override
    @Transactional
    public EmployeeDTO addEmployee(EmployeeDTO employee) {

        Optional<Employee> optionalEmployee = employeeRepository.findByEmail(employee.getEmail());
        if (optionalEmployee.isPresent()){
            throw new AlreadyExistException("An employee with this email already exists: " + employee.getEmail());
        }

        return mapper.mapToDTO(employeeRepository.save(mapper.mapToEntity(employee)));
    }

}
