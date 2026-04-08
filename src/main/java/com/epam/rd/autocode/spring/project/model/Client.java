package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "CLIENTS")
@Data
@NoArgsConstructor
public class Client extends User {

    private BigDecimal balance;

    public Client(UUID id, String email, String password, String name, BigDecimal balance, Role role){
        super(id, email, password, name, role);
        this.balance = balance;
    }

}
