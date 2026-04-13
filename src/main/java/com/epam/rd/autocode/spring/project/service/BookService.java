package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface BookService {

    Page<BookDTO> getAllBooks(Pageable pageable);

    BookDTO getBookById(UUID id);

    Page<BookDTO> getBookByName(String name, Pageable pageable);

    BookDTO updateBookById(UUID id, BookDTO book);

    void deleteBookByName(String name);

    BookDTO addBook(BookDTO book);
}
