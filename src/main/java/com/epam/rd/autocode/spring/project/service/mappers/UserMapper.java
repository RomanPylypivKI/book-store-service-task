package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO mapToDTO(User user);
    User mapToEntity(UserDTO userDTO);

}
