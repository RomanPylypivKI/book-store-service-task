package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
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

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository.findByClientEmail(clientEmail).orElseThrow(
                () -> new NotFoundException("No order found for this client: " + clientEmail)
        ).stream().map(this::mapToDTO).toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        return orderRepository.findByEmployeeEmail(employeeEmail).orElseThrow(
                () -> new NotFoundException("No orders found for this employee: " + employeeEmail)
        ).stream().map(this::mapToDTO).toList();
    }

    @Override
    public OrderDTO addOrder(OrderDTO order) {
        return mapToDTO(orderRepository.save(mapToEntity(order)));
    }

    private OrderDTO mapToDTO(Order order){
        return new OrderDTO(order.getClient().getEmail(), order.getEmployee().getEmail(), order.getOrderDate(),
                order.getPrice(), order.getBookItems().stream()
                .map(book -> new BookItemDTO(book.getBook().getName(), book.getQuantity())).toList());
    }

    private Order mapToEntity(OrderDTO dto){
        Order order = new Order();
        order.setClient(clientRepository.findByEmail(dto.getClientEmail()).orElseThrow(
                () -> new NotFoundException("Client not found.")));
        order.setEmployee(employeeRepository.findByEmail(dto.getEmployeeEmail()).orElseThrow(
                () -> new NotFoundException("Employee not found.")));
        order.setOrderDate(dto.getOrderDate());
        order.setPrice(dto.getPrice());
        order.setBookItems(dto.getBookItems().stream().map(bookItemDTO -> {
            BookItem item = new BookItem();
            item.setBook(bookRepository.findByName(bookItemDTO.getBookName()).orElseThrow(() -> new NotFoundException("Book not found.")));
            item.setQuantity(bookItemDTO.getQuantity());
            item.setOrder(order);
            return item;
        }).toList());
        return order;
    }
}
