package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.UserDTO;

import java.util.List;
import java.util.UUID;

public interface UserService {

    List<UserDTO> getAllUsers();
    UserDTO getById(UUID id);
    UserDTO getByEmail(String email);
    List<UserDTO> getByName(String name);
    UserDTO updateById(UUID id, UserDTO userDTO);
    void deleteById(UUID id);
    UserDTO addUser(UserDTO userDTO);

}
