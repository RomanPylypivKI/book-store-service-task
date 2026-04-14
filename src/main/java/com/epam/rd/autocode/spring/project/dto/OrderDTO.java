package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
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
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO{

    private UUID id;

    @Email
    @NotBlank
    private String userEmail;

    @NotBlank
    private String userName;

    @Past
    @NotNull
    private LocalDateTime orderDate;

    @NotNull
    private BigDecimal price;

    @NotNull
    private OrderStatus status;

    @NotNull
    private List<BookItemDTO> bookItems;
}
