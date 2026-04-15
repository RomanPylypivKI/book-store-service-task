package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.filter.BookFilter;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.spec.BookSpecification;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.mappers.BookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper mapper;

    @Override
    public Page<BookDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(mapper::mapToDTO);
    }

    @Override
    public BookDTO getBookById(UUID id){
        return mapper.mapToDTO((bookRepository.findById(id))
                .orElseThrow(() -> new NotFoundException("error.book.notfound")));
    }

    @Override
    public Page<BookDTO> getBookByName(String name, Pageable pageable) {
        return bookRepository.findByNameContainingIgnoreCase(name, pageable).map(mapper::mapToDTO);
    }

    @Override
    public Page<BookDTO> getFilteredBooks(BookFilter filter, Pageable pageable) {
        return bookRepository.findAll(BookSpecification.withFilter(filter), pageable).map(mapper::mapToDTO);
    }

    @Override
    public BookDTO updateBookById(UUID id, BookDTO book) {

        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.book.notfound"));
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
        existingBook.setImageUrl(book.getImageUrl());

        return mapper.mapToDTO(bookRepository.save(existingBook));
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        bookRepository.deleteByName(name).orElseThrow(() -> new NotFoundException("error.book.notfound"));
    }

    @Override
    @Transactional
    public BookDTO addBook(BookDTO book) {
        return mapper.mapToDTO(bookRepository.save(mapper.mapToEntity(book)));
    }

}
