package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.LoginDTO;
import com.epam.rd.autocode.spring.project.dto.auth.SignUpDTO;
import com.epam.rd.autocode.spring.project.model.RefreshToken;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.security.JwtService;
import com.epam.rd.autocode.spring.project.service.security.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Вимикаємо фільтри безпеки для тестування самого контролера
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UserService userService;

    private User testUser;
    private RefreshToken testRefreshToken;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setRole(Role.CLIENT);

        testRefreshToken = new RefreshToken();
        testRefreshToken.setToken("dummy-refresh-token");

        when(jwtService.generateToken(any(User.class))).thenReturn("dummy-jwt-token");
        when(jwtService.getJwtExpiration()).thenReturn(3600000L);

        when(refreshTokenService.createRefreshToken(any())).thenReturn(testRefreshToken);
        when(refreshTokenService.getRefreshTokenExpiration()).thenReturn(86400000L);
    }

    @Test
    public void testShowLoginForm() throws Exception {
        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    public void testShowSignUpForm() throws Exception {
        mockMvc.perform(get("/auth/signup"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/signup"));
    }

    @Test
    public void testLogin_Success() throws Exception {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // Мокаємо успішну аутентифікацію
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(testUser.getEmail(), testUser.getPassword()));

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .param("email", "test@example.com")
                        .param("password", "password123")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(cookie().exists("jwt_token"))
                .andExpect(cookie().exists("refresh_jwt"));
    }

    @Test
    public void testLogout() throws Exception {
        mockMvc.perform(get("/auth/logout")
                        .cookie(new Cookie("refresh_jwt", "dummy-refresh-token"))
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?logout"))
                .andExpect(cookie().maxAge("jwt_token", 0))
                .andExpect(cookie().maxAge("refresh_jwt", 0));

        Mockito.verify(refreshTokenService).deleteByToken("dummy-refresh-token");
    }

    @Test
    public void testRegister_Success() throws Exception {
        when(userRepository.findByEmail("newuser@example.com")).thenReturn(java.util.Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        mockMvc.perform(post("/auth/signup")
                        .with(csrf())
                        .param("email", "newuser@example.com")
                        .param("password", "password123")
                        .param("name", "New User")
                        .param("phone", "+380991234567")
                        .param("birthDate", "1990-01-01")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    public void testRegister_EmailAlreadyTaken() throws Exception {
        when(userRepository.findByEmail("test@example.com")).thenReturn(java.util.Optional.of(testUser));

        mockMvc.perform(post("/auth/signup")
                        .with(csrf())
                        .param("email", "test@example.com")
                        .param("password", "password123")
                        .param("name", "Test User")
                        .param("phone", "+380991234567")
                        .param("birthDate", "1990-01-01")
                )
                .andExpect(status().isOk())
                .andExpect(view().name("auth/signup"))
                .andExpect(model().attributeExists("error"));
    }
}