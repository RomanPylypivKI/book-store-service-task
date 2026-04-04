package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO{
    @NotBlank
    private String name;
    @NotBlank
    private String genre;
    @NotBlank
    private AgeGroup ageGroup;
    @NotBlank
    private BigDecimal price;
    @NotBlank
    @Past
    private LocalDate publicationDate;
    @NotBlank
    private String author;
    @NotBlank
    private Integer pages;
    private String characteristics;
    private String description;
    @NotBlank
    private Language language;
}
