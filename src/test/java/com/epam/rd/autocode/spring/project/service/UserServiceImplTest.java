package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.dto.filter.UserFilter;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.UserServiceImpl;
import com.epam.rd.autocode.spring.project.service.mappers.UserMapper;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserDTO testUserDTO;
    private UUID userId;
    private final String testEmail = "user@example.com";

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        testUser = new User(userId, testEmail, "encodedPassword", "+380991234567",
                "Test User", LocalDate.of(1990, 1, 1),
                new BigDecimal("100.00"), Role.CLIENT, null);
        testUserDTO = new UserDTO(userId, testEmail, "password123", "+380991234567",
                "Test User", LocalDate.of(1990, 1, 1),
                new BigDecimal("100.00"), Role.CLIENT, null);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ─── Helper methods ────────────────────────────────────────────────────────

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void setUpSecurityContext(String... authorities) {
        Authentication auth = mock(Authentication.class);
        List<GrantedAuthority> grantedAuthorities = List.of(authorities)
                .stream()
                .map(a -> (GrantedAuthority) () -> a)
                .toList();
        when(auth.getAuthorities()).thenReturn((Collection) grantedAuthorities);
        when(auth.getPrincipal()).thenReturn("someUser");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void setUpSecurityContextWithUser(User principal, String... authorities) {
        Authentication auth = mock(Authentication.class);
        List<GrantedAuthority> grantedAuthorities = List.of(authorities)
                .stream()
                .map(a -> (GrantedAuthority) () -> a)
                .toList();
        when(auth.getAuthorities()).thenReturn((Collection) grantedAuthorities);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    // ─── getAllUsers ───────────────────────────────────────────────────────────

    @Test
    void getAllUsers_ShouldReturnPageOfUserDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        when(userRepository.findAll(pageable)).thenReturn(userPage);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        Page<UserDTO> result = userService.getAllUsers(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(testUserDTO);
    }

    // ─── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_WhenExists_ShouldReturnUserDTO() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        UserDTO result = userService.getById(userId);

        assertThat(result).isEqualTo(testUserDTO);
    }

    @Test
    void getById_WhenNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(userId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.user.notfound");
    }

    // ─── getByEmail ────────────────────────────────────────────────────────────

    @Test
    void getByEmail_WhenExists_ShouldReturnUserDTO() {
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        UserDTO result = userService.getByEmail(testEmail);

        assertThat(result).isEqualTo(testUserDTO);
    }

    @Test
    void getByEmail_WhenNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getByEmail("unknown@test.com"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.user.notfound");
    }

    // ─── getByName ─────────────────────────────────────────────────────────────

    @Test
    void getByName_ShouldReturnPageOfMatchingUsers() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        when(userRepository.findByName("Test User", pageable)).thenReturn(userPage);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        Page<UserDTO> result = userService.getByName("Test User", pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    // ─── getFilteredUsers ──────────────────────────────────────────────────────

    @Test
    void getFilteredUsers_ShouldReturnFilteredPage() {
        Pageable pageable = PageRequest.of(0, 10);
        UserFilter filter = new UserFilter();
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(userPage);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        Page<UserDTO> result = userService.getFilteredUsers(filter, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    // ─── updateById ────────────────────────────────────────────────────────────

    @Test
    void updateById_AsSelf_ShouldUpdateBasicFields() {
        setUpSecurityContextWithUser(testUser, "order:read");
        testUserDTO.setPassword("newPass");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");
        when(userRepository.save(testUser)).thenReturn(testUser);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        UserDTO result = userService.updateById(userId, testUserDTO);

        assertThat(result).isEqualTo(testUserDTO);
        verify(userRepository).save(testUser);
    }

    @Test
    void updateById_AsEmployeeUpdatingClient_ShouldSucceed() {
        testUser.setRole(Role.CLIENT);
        setUpSecurityContextWithUser(new User(UUID.randomUUID(), "emp@example.com",
                "pass", "+380", "Employee", null, BigDecimal.ZERO, Role.EMPLOYEE, null),
                "order:read");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        assertThatCode(() -> userService.updateById(userId, testUserDTO))
                .doesNotThrowAnyException();
    }

    @Test
    void updateById_AsEmployeeUpdatingAdmin_ShouldThrowAccessDeniedException() {
        testUser.setRole(Role.ADMIN);
        UUID employeeId = UUID.randomUUID();
        setUpSecurityContextWithUser(new User(employeeId, "emp@example.com",
                "pass", "+380", "Employee", null, BigDecimal.ZERO, Role.EMPLOYEE, null),
                "order:read");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.updateById(userId, testUserDTO))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("error.employee.client.only");
    }

    // ─── deleteById ────────────────────────────────────────────────────────────

    @Test
    void deleteById_WhenExists_ShouldSetRoleToNoActive() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        userService.deleteById(userId);

        assertThat(testUser.getRole()).isEqualTo(Role.NO_ACTIVE);
        verify(userRepository).save(testUser);
    }

    @Test
    void deleteById_WhenNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteById(userId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.user.notfound");
    }

    // ─── addUser ───────────────────────────────────────────────────────────────

    @Test
    void addUser_WhenEmailIsNew_ShouldEncodePasswordAndSave() {
        testUserDTO.setPassword("plainPassword");
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(mapper.mapToEntity(testUserDTO)).thenReturn(testUser);
        when(userRepository.save(testUser)).thenReturn(testUser);
        when(mapper.mapToDTO(testUser)).thenReturn(testUserDTO);

        UserDTO result = userService.addUser(testUserDTO);

        assertThat(result).isEqualTo(testUserDTO);
        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(testUser);
        assertThat(testUserDTO.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void addUser_WhenEmailAlreadyTaken_ShouldThrowAlreadyExistException() {
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.addUser(testUserDTO))
                .isInstanceOf(AlreadyExistException.class)
                .hasMessage("error.email.taken");
        verify(userRepository, never()).save(any());
    }
}
