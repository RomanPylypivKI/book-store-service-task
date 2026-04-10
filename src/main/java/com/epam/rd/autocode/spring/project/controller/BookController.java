package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PreAuthorize("hasAuthority('book:read')")
    @GetMapping
    public ResponseEntity<List<BookDTO>> getBook(
            @RequestParam(required = false) UUID id,
            @RequestParam(required = false) String title
    ){
        if (id != null) return ResponseEntity.ok(List.of(bookService.getBookById(id)));
        if (title != null) return ResponseEntity.ok(bookService.getBookByName(title));
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @PreAuthorize("hasAuthority('book:update')")
    @PutMapping
    public ResponseEntity<BookDTO> updateBookById(
            @RequestParam(required = false) UUID id,
            @Valid @RequestBody BookDTO bookDTO){
        return ResponseEntity.status(HttpStatus.OK).body(bookService.updateBookById(id, bookDTO));
    }

    @PreAuthorize("hasAuthority('book:delete')")
    @DeleteMapping("/{book}")
    public ResponseEntity<Void> deleteBookByName(@PathVariable String book){
        bookService.deleteBookByName(book);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('book:write')")
    @PostMapping
    public ResponseEntity<BookDTO> addBook(@Valid @RequestBody BookDTO book){
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(book));
    }
}
