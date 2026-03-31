package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "client")
@Data
@NoArgsConstructor
public class Client extends User {

    private BigDecimal balance;

    public Client(Long id, String email, String password, String name, BigDecimal balance){
        super(id, email, password, name);
        this.balance = balance;
    }

}
