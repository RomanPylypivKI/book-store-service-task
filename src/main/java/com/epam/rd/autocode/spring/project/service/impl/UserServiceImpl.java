package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper mapper;

    @Override
    public List<UserDTO> getAllUser() {
        return userRepository.findAll().stream().map(mapper::mapToDTO).toList();
    }

    @Override
    public UserDTO getById(UUID id) {
        return mapper.mapToDTO(userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found.")));
    }

    @Override
    public UserDTO getByEmail(String email) {
        return mapper.mapToDTO(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found.")));
    }

    @Override
    public UserDTO getByName(String name) {
        return mapper.mapToDTO(userRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("User not found.")));
    }

    @Override
    public UserDTO updateById(UUID id, UserDTO userDTO) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
        if(!userDTO.getEmail().isBlank()) return null;

        return null;
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        userRepository.deleteById(id);
    }

    @Override
    public UserDTO addUser(UserDTO userDTO) {
        return null;
    }
}
