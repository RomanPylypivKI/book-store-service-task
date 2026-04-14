package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {

    Page<UserDTO> getAllUsers(Pageable pageable);
    UserDTO getById(UUID id);
    UserDTO getByEmail(String email);
    Page<UserDTO> getByName(String name, Pageable pageable);
    UserDTO updateById(UUID id, UserDTO userDTO);
    void deleteById(UUID id);
    UserDTO addUser(UserDTO userDTO);

}
