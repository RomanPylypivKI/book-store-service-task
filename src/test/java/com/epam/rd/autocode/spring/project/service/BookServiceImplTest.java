package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.filter.BookFilter;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.impl.BookServiceImpl;
import com.epam.rd.autocode.spring.project.service.mappers.BookMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper mapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;
    private BookDTO bookDTO;
    private UUID bookId;

    @BeforeEach
    void setUp() {
        bookId = UUID.randomUUID();
        book = new Book(bookId, "Test Book", Genre.FANTASY, AgeGroup.ADULT,
                new BigDecimal("15.99"), LocalDate.of(2020, 1, 1),
                "Author Name", 300, null, null, Language.ENGLISH, null);
        bookDTO = new BookDTO(bookId, "Test Book", Genre.FANTASY, AgeGroup.ADULT,
                new BigDecimal("15.99"), LocalDate.of(2020, 1, 1),
                "Author Name", 300, null, null, Language.ENGLISH, null);
    }

    @Test
    void getAllBooks_ShouldReturnPageOfBookDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(List.of(book));
        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(mapper.mapToDTO(book)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(bookDTO);
        verify(bookRepository).findAll(pageable);
    }

    @Test
    void getBookById_WhenExists_ShouldReturnBookDTO() {
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(mapper.mapToDTO(book)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookById(bookId);

        assertThat(result).isEqualTo(bookDTO);
    }

    @Test
    void getBookById_WhenNotFound_ShouldThrowNotFoundException() {
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(bookId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.book.notfound");
    }

    @Test
    void getBookByName_ShouldReturnFilteredPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(List.of(book));
        when(bookRepository.findByNameContainingIgnoreCase("Test", pageable)).thenReturn(bookPage);
        when(mapper.mapToDTO(book)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getBookByName("Test", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(bookDTO);
    }

    @Test
    void getFilteredBooks_ShouldReturnFilteredPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BookFilter filter = new BookFilter();
        Page<Book> bookPage = new PageImpl<>(List.of(book));
        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        when(mapper.mapToDTO(book)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getFilteredBooks(filter, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void updateBookById_WhenExists_ShouldUpdateFieldsAndReturnDTO() {
        BookDTO updatedDTO = new BookDTO(bookId, "Updated Book", Genre.MYSTERY, AgeGroup.TEEN,
                new BigDecimal("20.00"), LocalDate.of(2021, 6, 15),
                "New Author", 250, "some chars", "some desc", Language.UKRAINIAN, "/img.jpg");

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);
        when(mapper.mapToDTO(book)).thenReturn(updatedDTO);

        BookDTO result = bookService.updateBookById(bookId, updatedDTO);

        assertThat(result).isEqualTo(updatedDTO);
        verify(bookRepository).save(book);
        assertThat(book.getName()).isEqualTo("Updated Book");
        assertThat(book.getGenre()).isEqualTo(Genre.MYSTERY);
        assertThat(book.getPrice()).isEqualByComparingTo("20.00");
    }

    @Test
    void updateBookById_WhenNotFound_ShouldThrowNotFoundException() {
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBookById(bookId, bookDTO))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.book.notfound");
        verify(bookRepository, never()).save(any());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void deleteBookByName_WhenExists_ShouldDeleteWithoutException() {
        when(bookRepository.deleteByName("Test Book"))
                .thenReturn((Optional) Optional.of(Boolean.TRUE));

        assertThatCode(() -> bookService.deleteBookByName("Test Book"))
                .doesNotThrowAnyException();
        verify(bookRepository).deleteByName("Test Book");
    }

    @Test
    void deleteBookByName_WhenNotFound_ShouldThrowNotFoundException() {
        when(bookRepository.deleteByName("Unknown Title")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.deleteBookByName("Unknown Title"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.book.notfound");
    }

    @Test
    void addBook_ShouldSaveEntityAndReturnDTO() {
        when(mapper.mapToEntity(bookDTO)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(mapper.mapToDTO(book)).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookDTO);

        assertThat(result).isEqualTo(bookDTO);
        verify(mapper).mapToEntity(bookDTO);
        verify(bookRepository).save(book);
    }
}
