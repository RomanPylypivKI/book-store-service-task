package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;

import java.util.List;
import java.util.UUID;

public interface BookService {

    List<BookDTO> getAllBooks();

    BookDTO getBookById(UUID id);

    List<BookDTO> getBookByName(String name);

    BookDTO updateBookById(UUID id, BookDTO book);

    void deleteBookByName(String name);

    BookDTO addBook(BookDTO book);
}
