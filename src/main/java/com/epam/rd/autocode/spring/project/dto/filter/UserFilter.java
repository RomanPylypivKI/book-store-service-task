package com.epam.rd.autocode.spring.project.dto.filter;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class UserFilter {
    private String name;
    private String email;
    private Role role;
    private BigDecimal minBalance;
    private BigDecimal maxBalance;
}
