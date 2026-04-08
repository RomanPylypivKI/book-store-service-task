package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
public class Employee extends User{

    private String phone;
    @Column(name = "BIRTH_DATE")
    private LocalDate birthDate;

    public Employee(UUID id, String email, String password, String name, String phone, LocalDate birthDate, Role role){
        super(id, email, password, name, role);
        this.phone = phone;
        this.birthDate = birthDate;
    }

}