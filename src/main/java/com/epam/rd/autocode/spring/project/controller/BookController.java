package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PreAuthorize("hasAuthority('book:read')")
    @GetMapping
    public String getBooks(
            @RequestParam(required = false) String title,
            @PageableDefault(size = 8, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ){
        Page<BookDTO> books;
        if(title != null && !title.isEmpty()){
            books = bookService.getBookByName(title, pageable);
        } else {
            books = bookService.getAllBooks(pageable);
        }
        model.addAttribute("bookPage", books);
        model.addAttribute("currentTitle", title);
        return "books/books";
    }

    @PreAuthorize("hasAuthority('book:write')")
    @GetMapping("/new")
    public String showAddForm(Model model){
        model.addAttribute("bookDTO", new BookDTO());
        return "books/book-form";
    }

    @PreAuthorize("hasAuthority('book:update')")
    @GetMapping("/edit")
    public String showEditForm(@RequestParam UUID id, Model model){
        BookDTO book = bookService.getBookById(id);
        model.addAttribute("bookDTO", book);
        return "books/book-form";
    }

    @PreAuthorize("hasAnyAuthority('book:write', 'book:update')")
    @PostMapping("/save")
    public String saveBook(@Valid @ModelAttribute("bookDTO") BookDTO bookDTO, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "books/book-form";
        }
        if (bookDTO.getId() == null){
            bookService.addBook(bookDTO);
        } else {
            bookService.updateBookById(bookDTO.getId(), bookDTO);
        }
        return "redirect:/books";
    }

    @PreAuthorize("hasAuthority('book:delete')")
    @PostMapping("/delete/{title}")
    public String deleteBookByName(@PathVariable String title){
        bookService.deleteBookByName(title);
        return "redirect:/books";
    }

}
