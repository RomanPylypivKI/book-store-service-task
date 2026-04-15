package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private UUID id;

    @NotBlank(message = "{error.email.required}")
    @Email(message = "{error.email.invalid}")
    private String email;

    @Size(min = 5, max = 100, message = "{error.password.size}")
    private String password;

    @NotBlank(message = "{error.phone.required}")
    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "{error.phone.invalid}")
    private String phone;

    @NotBlank(message = "{error.name.required}")
    @Size(min = 2, max = 100, message = "{error.name.size}")
    private String name;

    @Past(message = "{error.birthdate.past}")
    private LocalDate birthDate;

    @DecimalMin(value = "0.0", inclusive = true, message = "{error.balance.negative}")
    private BigDecimal balance;

    @NotNull(message = "{error.role.required}")
    private Role role;

    private String photoUrl;

}
