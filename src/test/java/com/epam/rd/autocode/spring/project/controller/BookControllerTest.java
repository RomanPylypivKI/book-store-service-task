package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.impl.FileStorageService;
import com.epam.rd.autocode.spring.project.service.security.JwtService;
import com.epam.rd.autocode.spring.project.service.security.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @MockBean
    private UserService userService;

    private BookDTO sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new BookDTO();
        sampleBook.setId(UUID.randomUUID());
        sampleBook.setName("Test Book");
        sampleBook.setAuthor("Test Author");
        sampleBook.setGenre(Genre.FANTASY);
        sampleBook.setPrice(new BigDecimal("10.00"));
        sampleBook.setPages(100);
        sampleBook.setPublicationDate(LocalDate.now().minusDays(1));
        sampleBook.setLanguage(Language.ENGLISH);
        sampleBook.setAgeGroup(AgeGroup.ADULT);
    }

    @Test
    @WithMockUser(authorities = "book:read")
    public void testGetBooks() throws Exception {
        Page<BookDTO> page = new PageImpl<>(Collections.singletonList(sampleBook));

        when(bookService.getFilteredBooks(any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/books"))
                .andExpect(model().attributeExists("bookPage"));
    }

    @Test
    @WithMockUser(authorities = "book:read")
    public void testGetBookDetails() throws Exception {
        UUID id = sampleBook.getId();
        when(bookService.getBookById(id)).thenReturn(sampleBook);

        mockMvc.perform(get("/books/" + id))
                .andExpect(status().isOk())
                .andExpect(view().name("books/details"))
                .andExpect(model().attribute("book", sampleBook));
    }

    @Test
    @WithMockUser(authorities = "book:update")
    public void testShowEditForm() throws Exception {
        UUID id = sampleBook.getId();
        when(bookService.getBookById(id)).thenReturn(sampleBook);

        mockMvc.perform(get("/books/edit").param("id", id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("books/book-form"))
                .andExpect(model().attribute("bookDTO", sampleBook));
    }

    @Test
    @WithMockUser(authorities = "book:write")
    public void testSaveNewBook_Success() throws Exception {
        mockMvc.perform(post("/books/save")
                        .with(csrf())
                        .param("name", sampleBook.getName())
                        .param("author", sampleBook.getAuthor())
                        .param("genre", sampleBook.getGenre().name())
                        .param("price", sampleBook.getPrice().toString())
                        .param("pages", String.valueOf(sampleBook.getPages()))
                        .param("publicationDate", sampleBook.getPublicationDate().toString())
                        .param("language", sampleBook.getLanguage().name())
                        .param("ageGroup", sampleBook.getAgeGroup().name())
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    @Test
    @WithMockUser(authorities = "book:delete")
    public void testDeleteBook() throws Exception {
        String title = "TestBook";

        mockMvc.perform(post("/books/delete/" + title).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    @Test
    @WithMockUser(authorities = "book:write")
    public void testShowAddForm() throws Exception {
        mockMvc.perform(get("/books/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/book-form"))
                .andExpect(model().attributeExists("bookDTO"));
    }

    @Test
    @WithMockUser(authorities = "book:update")
    public void testSaveExistingBook_Success() throws Exception {
        UUID id = sampleBook.getId();
        when(bookService.updateBookById(eq(id), any())).thenReturn(sampleBook);

        mockMvc.perform(post("/books/save")
                        .with(csrf())
                        .param("id", id.toString())
                        .param("name", sampleBook.getName())
                        .param("author", sampleBook.getAuthor())
                        .param("genre", sampleBook.getGenre().name())
                        .param("price", sampleBook.getPrice().toString())
                        .param("pages", String.valueOf(sampleBook.getPages()))
                        .param("publicationDate", sampleBook.getPublicationDate().toString())
                        .param("language", sampleBook.getLanguage().name())
                        .param("ageGroup", sampleBook.getAgeGroup().name())
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }
}