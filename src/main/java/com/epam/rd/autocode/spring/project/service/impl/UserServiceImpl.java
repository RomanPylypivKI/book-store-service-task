package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.dto.filter.UserFilter;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.repo.spec.UserSpecification;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        log.info("Get all users");
        return userRepository.findAll(pageable).map(mapper::mapToDTO);
    }

    @Override
    public UserDTO getById(UUID id) {
        log.info("Get user by id: {}", id);
        return mapper.mapToDTO(userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.user.notfound")));
    }

    @Override
    public UserDTO getByEmail(String email) {
        log.info("Get user by email: {}", email);
        return mapper.mapToDTO(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.user.notfound")));
    }

    @Override
    public Page<UserDTO> getByName(String name, Pageable pageable) {
        log.info("Get users: {}", name);
        return userRepository.findByName(name, pageable).map(mapper::mapToDTO);
    }

    @Override
    public Page<UserDTO> getFilteredUsers(UserFilter filter, Pageable pageable) {
        log.info("Get filtered users");
        return userRepository.findAll(UserSpecification.withFilter(filter), pageable).map(mapper::mapToDTO);
    }

    @Override
    @Transactional
    public UserDTO updateById(UUID id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.user.notfound"));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Set<String> authorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        if (!authorities.contains("user:write")) {
            UUID currentUserId = (auth.getPrincipal() instanceof User u) ? u.getId() : null;
            if (!id.equals(currentUserId) && user.getRole() != Role.CLIENT) {
                throw new AccessDeniedException("error.employee.client.only");
            }
        }

        if (authorities.contains("user:write")) {
            if (userDTO.getRole() != null) {
                log.info("Start set role");
                user.setRole(userDTO.getRole());
                log.info("Completed");
            }
            if (userDTO.getBalance() != null) {
                log.info("Admin updating balance");
                user.setBalance(userDTO.getBalance());
            }
        }
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        if (userDTO.getBirthDate() != null) {
            user.setBirthDate(userDTO.getBirthDate());
        }

        if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
            log.info("Change password");
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            log.info("Changed");
        }

        if (userDTO.getPhotoUrl() != null && !userDTO.getPhotoUrl().isBlank()) {
            user.setPhotoUrl(userDTO.getPhotoUrl());
        }

        return mapper.mapToDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("error.user.notfound"));
        user.setRole(Role.NO_ACTIVE);
        userRepository.save(user);
        log.info("User no active");
    }

    @Override
    public UserDTO addUser(UserDTO userDTO) {
        Optional<User> user = userRepository.findByEmail(userDTO.getEmail());
        if(user.isPresent()){
            throw new AlreadyExistException("error.email.taken");
        }
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        userDTO.setBalance(BigDecimal.ZERO);
        return mapper.mapToDTO(userRepository.save(mapper.mapToEntity(userDTO)));
    }
}
