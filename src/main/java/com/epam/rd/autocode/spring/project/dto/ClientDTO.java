package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.validation.constraints.*;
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
    @PositiveOrZero
    private BigDecimal balance;
    @NotNull
    private Role role;
}
