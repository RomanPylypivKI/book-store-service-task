package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.filter.OrderFilter;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.repo.spec.OrderSpecification;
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
                .orElseThrow(() -> new NotFoundException("error.book.notfound"));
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
    public OrderDTO getById(UUID id) {
        return mapper.mapToDTO(orderRepository.findById(id).orElseThrow(() -> new NotFoundException("error.order.notfound")));
    }

    @Override
    public Page<OrderDTO> getOrdersByUser(String email, Pageable pageable) {
        return orderRepository.findAllByUserEmail(email, pageable).map(mapper::mapToDTO);
    }

    @Override
    public OrderDTO addOrder(OrderDTO orderDTO, String email) {
        Order order = mapper.mapToEntity(orderDTO);
        order.setUser(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.user.notfound")));
        if (order.getBookItems() != null) {
            order.getBookItems().forEach(item -> {
                Book book = bookRepository.findById(item.getBook().getId())
                        .orElseThrow(() -> new NotFoundException("error.book.notfound"));
                item.setBook(book);
                item.setOrder(order);
            });
        }

        return mapper.mapToDTO(orderRepository.save(order));
    }

    /**
     * Cancel order by ADMIN or EMPLOYEE — blocked only for CANCELLED or COMPLETED.
     * Refunds balance for PAID or SHIPPED orders.
     */
    @Override
    @Transactional
    public void cancelOrder(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.order.notfound"));
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("error.order.cancel.impossible");
        }
        refundIfPaid(order);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    /**
     * Cancel order by CLIENT — blocked for SHIPPED, COMPLETED or already CANCELLED.
     */
    @Override
    @Transactional
    public void cancelOrderAsClient(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.order.notfound"));
        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.COMPLETED
                || order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("error.order.cancel.shipped");
        }
        refundIfPaid(order);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    /**
     * Update order status by ADMIN or EMPLOYEE — blocked for CANCELLED orders.
     */
    @Override
    @Transactional
    public void updateOrderStatus(UUID id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.order.notfound"));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("error.order.status.cancelled");
        }
        order.setStatus(newStatus);
        orderRepository.save(order);
    }

    @Override
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(mapper::mapToDTO);
    }

    @Override
    public Page<OrderDTO> getFilteredOrders(OrderFilter filter, Pageable pageable) {
        return orderRepository.findAll(OrderSpecification.withFilter(filter), pageable).map(mapper::mapToDTO);
    }

    @Override
    @Transactional
    public void deleteOrder(UUID id) {
        orderRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void checkoutCart(String email) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseThrow(() -> new NotFoundException("error.cart.notfound"));
        if (cart.getBookItems() == null || cart.getBookItems().isEmpty()) {
            throw new IllegalStateException("Ваш кошик порожній");
        }
        User user = cart.getUser();
        BigDecimal totalPrice = cart.getPrice();
        if (user.getBalance() == null || user.getBalance().compareTo(totalPrice) < 0) {
            throw new IllegalStateException("error.balance.massage");
        }
        user.setBalance(user.getBalance().subtract(totalPrice));
        userRepository.save(user);
        cart.setStatus(OrderStatus.PAID);
        cart.setOrderDate(LocalDateTime.now());
        orderRepository.save(cart);
    }

    @Override
    public void removeBookFromCart(String email, UUID bookId) {
        Order cart = orderRepository.findByUserEmailAndStatus(email, OrderStatus.CART)
                .orElseThrow(() -> new NotFoundException("error.cart.notfound"));
        BookItem itemToRemove = cart.getBookItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("error.book.notfound"));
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
                .orElseThrow(() -> new NotFoundException("error.cart.notfound"));
        BookItem item = cart.getBookItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("error.book.notfound"));

        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cart.setPrice(cart.getPrice().subtract(item.getBook().getPrice()));
            orderRepository.save(cart);
        } else {
            removeBookFromCart(email, bookId);
        }
    }

    @Override
    public boolean isOrderOwner(UUID orderId, UUID userId) {
        return orderRepository.findById(orderId)
                .map(order -> order.getUser().getId().equals(userId))
                .orElse(false);
    }

    private void refundIfPaid(Order order) {
        if (order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.SHIPPED) {
            User user = order.getUser();
            BigDecimal balance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
            user.setBalance(balance.add(order.getPrice()));
            userRepository.save(user);
        }
    }

    private Order createNewCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.user.notfound"));

        Order newCart = new Order();
        newCart.setUser(user);
        newCart.setStatus(OrderStatus.CART);
        newCart.setOrderDate(LocalDateTime.now());
        newCart.setPrice(BigDecimal.ZERO);
        newCart.setBookItems(new ArrayList<>());

        return orderRepository.save(newCart);
    }
}
