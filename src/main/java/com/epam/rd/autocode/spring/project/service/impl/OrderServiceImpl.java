package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.mappers.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final OrderMapper mapper;

    @Override
    public List<OrderDTO> getOrdersByUser(String email) {
        return orderRepository.findByUserEmail(email).orElseThrow(
                () -> new NotFoundException("No order found for this client: " + email)
        ).stream().map(mapper::mapToDTO).toList();
    }

    @Override
    public OrderDTO addOrder(OrderDTO orderDTO, String email) {
        Order order = mapper.mapToEntity(orderDTO);
        order.setUser(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found.")));
        if (order.getBookItems() != null) {
            order.getBookItems().forEach(item -> {
                Book book = bookRepository.findByName(item.getBook().getName())
                        .orElseThrow(() -> new NotFoundException("Book not found: " + item.getBook().getName()));
                item.setBook(book);
                item.setOrder(order);
            });
        }

        return mapper.mapToDTO(orderRepository.save(order));
    }

    @Override
    public List<OrderDTO> getAllOrders(){
        return orderRepository.findAll().stream().map(mapper::mapToDTO).toList();
    }

    @Override
    @Transactional
    public void deleteOrder(UUID id) {
        userRepository.deleteById(id);
    }
}
