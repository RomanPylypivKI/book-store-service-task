package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBook(){
        return ResponseEntity.status(HttpStatus.OK).body(bookService.getAllBooks());
    }

    @GetMapping("/{book}")
    public ResponseEntity<BookDTO> getBookByName(@PathVariable String book){
        return ResponseEntity.status(HttpStatus.OK).body(bookService.getBookByName(book));
    }

    @PutMapping("/{book}")
    public ResponseEntity<BookDTO> updateBookByName(@PathVariable String book, @Valid @RequestBody BookDTO bookDTO){
        return ResponseEntity.status(HttpStatus.OK).body(bookService.updateBookByName(book, bookDTO));
    }

    @DeleteMapping("/{book}")
    public ResponseEntity<Void> deleteBookByName(@PathVariable String book){
        bookService.deleteBookByName(book);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<BookDTO> addBook(@Valid @RequestBody BookDTO book){
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(book));
    }
}
