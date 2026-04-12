package com.epam.rd.autocode.spring.project.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDTO {

    @NotBlank(message = "error.email.required")
    @Email
    private String email;

    @NotBlank(message = "error.password.required")
    @Size(min = 5)
    private String password;

}
