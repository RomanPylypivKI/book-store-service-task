package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO{

    private UUID id;

    @NotBlank(message = "{error.book.name.required}")
    @Size(max = 255, message = "{error.book.name.size}")
    private String name;
    @NotNull(message = "{error.book.genre.required}")
    private Genre genre;
    @NotNull(message = "{error.book.ageGroup.required}")
    private AgeGroup ageGroup;
    @NotNull(message = "{error.book.price.required}")
    @Positive(message = "{error.book.price.positive}")
    private BigDecimal price;
    @NotNull(message = "{error.book.date.required}")
    @Past(message = "{error.book.date.past}")
    private LocalDate publicationDate;
    @NotBlank(message = "{error.book.author.required}")
    @Size(max = 255, message = "{error.book.author.size}")
    private String author;
    @NotNull(message = "{error.book.pages.required}")
    @Positive(message = "{error.book.pages.positive}")
    private Integer pages;
    @Size(max = 1000, message = "{error.book.characteristics.size}")
    private String characteristics;
    @Size(max = 2000, message = "{error.book.description.size}")
    private String description;
    @NotNull(message = "{error.book.language.required}")
    private Language language;

    private String imageUrl;
}
