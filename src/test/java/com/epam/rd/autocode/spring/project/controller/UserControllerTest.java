package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.impl.FileStorageService;
import com.epam.rd.autocode.spring.project.service.security.JwtService;
import com.epam.rd.autocode.spring.project.service.security.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    private UserDTO sampleUser;
    private final UUID testUserId = UUID.randomUUID();
    private final String testUsername = "test@example.com";

    @BeforeEach
    void setUp() {
        sampleUser = new UserDTO();
        sampleUser.setId(testUserId);
        sampleUser.setEmail(testUsername);
        sampleUser.setRole(Role.ADMIN);
        sampleUser.setPassword("password123");
        sampleUser.setName("Test User");
        sampleUser.setPhone("+380991234567");
    }

    @Test
    @WithMockUser(authorities = "user:read")
    public void testGetAllUsers() throws Exception {
        Page<UserDTO> page = new PageImpl<>(Collections.singletonList(sampleUser));
        when(userService.getFilteredUsers(any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("users/users"))
                .andExpect(model().attributeExists("userPage"));
    }

    @Test
    @WithMockUser(username = "test@example.com", authorities = "user:read")
    public void testGetMyProfile() throws Exception {
        when(userService.getByEmail(testUsername)).thenReturn(sampleUser);

        mockMvc.perform(get("/users/me"))
                .andExpect(status().isOk())
                .andExpect(view().name("users/profile"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    @WithMockUser(authorities = "user:write")
    public void testShowAddForm() throws Exception {
        mockMvc.perform(get("/users/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("users/add"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    @WithMockUser(authorities = "user:write")
    public void testAddUser_Success() throws Exception {
        mockMvc.perform(post("/users/add")
                        .with(csrf())
                        .flashAttr("user", sampleUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        Mockito.verify(userService).addUser(any(UserDTO.class));
    }

    @Test
    @WithMockUser(authorities = "user:write")
    public void testAddUser_ThrowsException() throws Exception {
        String errorMessage = "error.user.notfound";
        doThrow(new RuntimeException(errorMessage)).when(userService).addUser(any(UserDTO.class));

        mockMvc.perform(post("/users/add")
                        .with(csrf())
                        .flashAttr("user", sampleUser))
                .andExpect(status().isOk())
                .andExpect(view().name("users/add"))
                .andExpect(model().attribute("errorMessage", errorMessage));
    }

    @Test
    @WithMockUser(authorities = "user:update")
    public void testShowEditForm() throws Exception {
        sampleUser.setRole(Role.CLIENT);
        when(userService.getById(testUserId)).thenReturn(sampleUser);

        mockMvc.perform(get("/users/edit/" + testUserId))
                .andExpect(status().isOk())
                .andExpect(view().name("users/edit"))
                .andExpect(model().attribute("user", sampleUser));
    }

    @Test
    @WithMockUser(username = "test@example.com", authorities = "user:update")
    public void testUpdateUser() throws Exception {
        sampleUser.setRole(Role.CLIENT);
        when(userService.getById(testUserId)).thenReturn(sampleUser);
        mockMvc.perform(post("/users/update/" + testUserId)
                        .with(csrf())
                        .flashAttr("user", sampleUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        Mockito.verify(userService).updateById(eq(testUserId), any(UserDTO.class));
    }

    @Test
    @WithMockUser(authorities = "user:delete")
    public void testDeleteUser_WithDeleteAuthority() throws Exception {
        mockMvc.perform(post("/users/delete/" + testUserId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        Mockito.verify(userService).deleteById(testUserId);
    }

    @Test
    @WithMockUser(authorities = "user:update")
    public void testDeleteUser_EmployeeDeletesNonClient() throws Exception {
        sampleUser.setRole(Role.ADMIN);
        when(userService.getById(testUserId)).thenReturn(sampleUser);

        mockMvc.perform(post("/users/delete/" + testUserId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/users?deleteError=*"));

        Mockito.verify(userService, Mockito.never()).deleteById(testUserId);
    }
}