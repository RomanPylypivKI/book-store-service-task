package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.filter.BookFilter;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.impl.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
@Slf4j
public class BookController {

    private final BookService bookService;
    private final FileStorageService fileStorageService;

    @PreAuthorize("hasAuthority('book:read')")
    @GetMapping
    public String getBooks(
            @ModelAttribute BookFilter filter,
            @PageableDefault(size = 8, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        log.info("Get books with filter");
        Page<BookDTO> books = bookService.getFilteredBooks(filter, pageable);
        model.addAttribute("bookPage", books);
        model.addAttribute("filter", filter);
        model.addAttribute("languages", Language.values());
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("genres", Genre.values());
        return "books/books";
    }

    @PreAuthorize("hasAuthority('book:write')")
    @GetMapping("/new")
    public String showAddForm(Model model) {
        log.info("Create a new book");
        model.addAttribute("bookDTO", new BookDTO());
        return "books/book-form";
    }

    @PreAuthorize("hasAuthority('book:update')")
    @GetMapping("/edit")
    public String showEditForm(@RequestParam UUID id, Model model) {
        log.info("Start update a book");
        BookDTO book = bookService.getBookById(id);
        model.addAttribute("bookDTO", book);
        return "books/book-form";
    }

    @PreAuthorize("hasAnyAuthority('book:write', 'book:update')")
    @PostMapping("/save")
    public String saveBook(@Valid @ModelAttribute("bookDTO") BookDTO bookDTO,
                           BindingResult bindingResult,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "books/book-form";
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String imageUrl = fileStorageService.storeFile(imageFile, "book");
                bookDTO.setImageUrl(imageUrl);
            } catch (IOException e) {
                log.error("Failed to store book image", e);
            }
        }

        if (bookDTO.getId() == null) {
            bookService.addBook(bookDTO);
            log.info("Created a new book");
        } else {
            bookService.updateBookById(bookDTO.getId(), bookDTO);
            log.info("Updated a book");
        }
        return "redirect:/books";
    }

    @PreAuthorize("hasAuthority('book:delete')")
    @PostMapping("/delete/{title}")
    public String deleteBookByName(@PathVariable String title) {
        log.info("Delete a book: {}", title);
        bookService.deleteBookByName(title);
        log.info("Deleted a book: {}", title);
        return "redirect:/books";
    }

    @GetMapping("/{id}")
    public String getBookDetails(@PathVariable UUID id, Model model) {
        BookDTO book = bookService.getBookById(id);
        model.addAttribute("book", book);
        return "books/details";
    }

}
