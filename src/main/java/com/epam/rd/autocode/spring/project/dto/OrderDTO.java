package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO{
    @Email
    @NotBlank
    private String clientEmail;
    @Email
    @NotBlank
    private String employeeEmail;
    @Past
    @NotNull
    private LocalDateTime orderDate;
    @NotNull
    private BigDecimal price;
    @NotNull
    private List<BookItemDTO> bookItems;
}
