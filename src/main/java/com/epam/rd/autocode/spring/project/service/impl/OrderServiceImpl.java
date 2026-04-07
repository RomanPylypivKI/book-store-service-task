package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.mappers.BookItemMapper;
import com.epam.rd.autocode.spring.project.service.mappers.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final OrderMapper mapper;

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository.findByClientEmail(clientEmail).orElseThrow(
                () -> new NotFoundException("No order found for this client: " + clientEmail)
        ).stream().map(mapper::mapToDTO).toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        return orderRepository.findByEmployeeEmail(employeeEmail).orElseThrow(
                () -> new NotFoundException("No orders found for this employee: " + employeeEmail)
        ).stream().map(mapper::mapToDTO).toList();
    }

    @Override
    public OrderDTO addOrder(OrderDTO orderDTO, String clientEmail) {
        Order order = mapper.mapToEntity(orderDTO);
        order.setClient(clientRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new NotFoundException("Client not found.")));
        order.setEmployee(employeeRepository.findByEmail(orderDTO.getEmployeeEmail())
                .orElseThrow(() -> new NotFoundException("Employee not found.")));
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
}
