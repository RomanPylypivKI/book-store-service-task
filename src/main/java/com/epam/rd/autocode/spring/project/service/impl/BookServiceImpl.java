package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.Transient;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    @Override
    public BookDTO getBookByName(String name) {
        return mapToDTO(bookRepository.findByName(name).orElseThrow(() -> new NotFoundException("Book not found: " + name)));
    }

    @Override
    public BookDTO updateBookByName(String name, BookDTO book) {

        Book existingBook = bookRepository.findByName(name).orElseThrow(() -> new NotFoundException("Book not found: " + name));
        existingBook.setName(book.getName());
        existingBook.setGenre(book.getGenre());
        existingBook.setAgeGroup(book.getAgeGroup());
        existingBook.setPrice(book.getPrice());
        existingBook.setPublicationDate(book.getPublicationDate());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPages(book.getPages());
        existingBook.setCharacteristics(book.getCharacteristics());
        existingBook.setDescription(book.getDescription());
        existingBook.setLanguage(book.getLanguage());

        return mapToDTO(bookRepository.save(existingBook));
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        bookRepository.deleteByName(name).orElseThrow(() -> new NotFoundException("Book not found: " + name));
    }

    @Override
    public BookDTO addBook(BookDTO book) {
        return mapToDTO(bookRepository.save(mapToEntity(book)));
    }

    private BookDTO mapToDTO(Book book){
        return new BookDTO(book.getName(), book.getGenre(), book.getAgeGroup(), book.getPrice(),
                book.getPublicationDate(), book.getAuthor(), book.getPages(), book.getCharacteristics(),
                book.getDescription(), book.getLanguage());
    }

    private Book mapToEntity(BookDTO book){
        return new Book(null, book.getName(), book.getGenre(), book.getAgeGroup(), book.getPrice(),
                book.getPublicationDate(), book.getAuthor(), book.getPages(), book.getCharacteristics(),
                book.getDescription(), book.getLanguage());
    }
}
