package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO{
    @Email
    @NotBlank
    private String email;
    @Size(min = 5)
    @NotBlank
    private String password;
    @NotBlank
    private String name;
    @Positive
    private BigDecimal balance;
}
