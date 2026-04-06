package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        Optional<Employee> employeeOptional = employeeRepository.findByEmail(email);
        if(employeeOptional.isPresent()){
            Employee employee = employeeOptional.get();
            return User.withUsername(employee.getEmail())
                    .password(employee.getPassword())
                    .authorities(employee.getRole().getAuthorities())
                    .build();
        }

        Optional<Client> clientOptional = clientRepository.findByEmail(email);
        if(clientOptional.isPresent()){
            Client client = clientOptional.get();
            return User.withUsername(client.getEmail())
                    .password(client.getPassword())
                    .authorities(client.getRole().getAuthorities())
                    .build();
        }

        throw new UsernameNotFoundException("User " + email + " not found");
    }
}
