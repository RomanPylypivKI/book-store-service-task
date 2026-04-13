package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.mappers.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final OrderMapper mapper;

    @Override
    public OrderDTO getCart(String email) {
        return orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .map(mapper::mapToDTO)
                .orElseGet(() -> {
                    OrderDTO emptyCart = new OrderDTO();
                    emptyCart.setUserEmail(email);
                    emptyCart.setPrice(BigDecimal.ZERO);
                    emptyCart.setBookItems(new ArrayList<>());
                    return emptyCart;
                });
    }

    @Override
    @Transactional
    public OrderDTO addBookToCart(String email, UUID bookId) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseGet(() -> createNewCart(email));
        Optional<BookItem> existingItem = cart.getBookItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found"));
        if (existingItem.isPresent()) {
            BookItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
        } else {
            BookItem newItem = new BookItem();
            newItem.setBook(book);
            newItem.setOrder(cart);
            newItem.setQuantity(1);
            cart.getBookItems().add(newItem);
        }
        BigDecimal currentPrice = cart.getPrice() != null ? cart.getPrice() : BigDecimal.ZERO;
        cart.setPrice(currentPrice.add(book.getPrice()));
        return mapper.mapToDTO(orderRepository.save(cart));
    }

    @Override
    public Page<OrderDTO> getOrdersByUser(String email, Pageable pageable) {
        return orderRepository.findAllByUserEmail(email, pageable).map(mapper::mapToDTO);
    }

    @Override
    public OrderDTO addOrder(OrderDTO orderDTO, String email) {
        Order order = mapper.mapToEntity(orderDTO);
        order.setUser(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found.")));
        if (order.getBookItems() != null) {
            order.getBookItems().forEach(item -> {
                Book book = bookRepository.findById(item.getBook().getId())
                        .orElseThrow(() -> new NotFoundException("Book not found: " + item.getBook().getName()));
                item.setBook(book);
                item.setOrder(order);
            });
        }

        return mapper.mapToDTO(orderRepository.save(order));
    }

    @Override
    public Page<OrderDTO> getAllOrders(Pageable pageable){
        return orderRepository.findAll(pageable).map(mapper::mapToDTO);
    }

    @Override
    @Transactional
    public void deleteOrder(UUID id) {
        orderRepository.deleteById(id);
    }

    @Override
    public void checkoutCart(String email) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseThrow(() -> new NotFoundException("Кошик порожній або не знайдений"));

        if (cart.getBookItems() == null || cart.getBookItems().isEmpty()) {
            throw new IllegalStateException("Не можна оформити порожній кошик");
        }

        cart.setStatus(OrderStatus.PAID);
        orderRepository.save(cart);
    }

    @Override
    public void removeBookFromCart(String email, UUID bookId) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseThrow(() -> new NotFoundException("Cart not found"));
        BookItem itemToRemove = cart.getBookItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Book not found in cart"));
        BigDecimal totalItemPrice = itemToRemove.getBook().getPrice()
                .multiply(BigDecimal.valueOf(itemToRemove.getQuantity()));
        cart.setPrice(cart.getPrice().subtract(totalItemPrice));
        cart.getBookItems().remove(itemToRemove);
        orderRepository.save(cart);
    }

    @Override
    @Transactional
    public void decreaseBookQuantity(String email, UUID bookId) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseThrow(() -> new NotFoundException("Cart not found"));
        BookItem item = cart.getBookItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Book not found"));

        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cart.setPrice(cart.getPrice().subtract(item.getBook().getPrice()));
            orderRepository.save(cart);
        } else {
            removeBookFromCart(email, bookId);
        }
    }

    private Order createNewCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Order newCart = new Order();
        newCart.setUser(user);
        newCart.setStatus(OrderStatus.CART);
        newCart.setOrderDate(LocalDateTime.now());
        newCart.setPrice(BigDecimal.ZERO);
        newCart.setBookItems(new ArrayList<>());

        return orderRepository.save(newCart);
    }
}
