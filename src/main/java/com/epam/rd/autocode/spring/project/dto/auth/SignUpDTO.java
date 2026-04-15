package com.epam.rd.autocode.spring.project.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SignUpDTO {

    @NotBlank(message = "{error.name.required}")
    @Size(min = 2, max = 100, message = "{error.name.size}")
    private String name;

    @NotBlank(message = "{error.email.required}")
    @Email(message = "{error.email.invalid}")
    private String email;

    @NotBlank(message = "{error.password.required}")
    @Size(min = 5, max = 100, message = "{error.password.size}")
    private String password;

    @NotBlank(message = "{error.phone.required}")
    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "{error.phone.invalid}")
    private String phone;

    @NotNull(message = "{error.birthdate.required}")
    @Past(message = "{error.birthdate.past}")
    private LocalDate birthDate;

}
