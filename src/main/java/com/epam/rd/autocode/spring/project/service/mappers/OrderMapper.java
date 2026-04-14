package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = BookItemMapper.class)
public interface OrderMapper {

    @Mapping(source = "user.email", target = "userEmail")
    @Mapping(source = "user.name", target = "userName")
    OrderDTO mapToDTO(Order order);
    @Mapping(source = "userEmail", target = "user.email")
    @Mapping(source = "userName", target = "user.name")
    Order mapToEntity(OrderDTO orderDTO);

}
