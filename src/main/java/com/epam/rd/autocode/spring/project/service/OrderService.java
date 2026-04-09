package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;

import java.util.*;

public interface OrderService {

    List<OrderDTO> getOrdersByUser(String email);

    OrderDTO addOrder(OrderDTO order, String email);
    List<OrderDTO> getAllOrders();

    void deleteOrder(UUID id);
}
