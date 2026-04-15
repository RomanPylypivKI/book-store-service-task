package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.filter.OrderFilter;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

public interface OrderService {

    OrderDTO getCart(String email);
    OrderDTO addBookToCart(String email, UUID bookId);

    OrderDTO getById(UUID id);
    Page<OrderDTO> getOrdersByUser(String email, Pageable pageable);
    Page<OrderDTO> getAllOrders(Pageable pageable);
    Page<OrderDTO> getFilteredOrders(OrderFilter filter, Pageable pageable);

    OrderDTO addOrder(OrderDTO order, String email);
    void cancelOrder(UUID id);
    void cancelOrderAsClient(UUID id);
    void updateOrderStatus(UUID id, OrderStatus newStatus);
    void deleteOrder(UUID id);
    void checkoutCart(String email);

    void removeBookFromCart(String email, UUID bookId);
    void decreaseBookQuantity(String email, UUID bookId);

    boolean isOrderOwner(UUID orderId, UUID userId);
}
