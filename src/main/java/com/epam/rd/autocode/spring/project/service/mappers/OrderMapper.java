package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = BookItemMapper.class)
public interface OrderMapper {

    @Mapping(source = "client.email", target = "clientEmail")
    @Mapping(source = "employee.email", target = "employeeEmail")
    OrderDTO mapToDTO(Order order);
    @Mapping(source = "clientEmail", target = "client.email")
    @Mapping(source = "employeeEmail", target = "employee.email")
    Order mapToEntity(OrderDTO orderDTO);

}
