package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.filter.OrderFilter;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.OrderServiceImpl;
import com.epam.rd.autocode.spring.project.service.mappers.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private OrderMapper mapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User testUser;
    private Book testBook;
    private Order testCart;
    private OrderDTO testOrderDTO;
    private UUID orderId;
    private UUID bookId;
    private UUID userId;
    private final String testEmail = "user@example.com";

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        bookId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testUser = new User(userId, testEmail, "password", "+380991234567",
                "Test User", LocalDate.of(1990, 1, 1),
                new BigDecimal("200.00"), Role.CLIENT, null);

        testBook = new Book(bookId, "Test Book", Genre.FANTASY, AgeGroup.ADULT,
                new BigDecimal("50.00"), LocalDate.of(2020, 1, 1),
                "Author", 300, null, null, Language.ENGLISH, null);

        testCart = new Order(orderId, testUser, LocalDateTime.now(),
                new BigDecimal("50.00"), OrderStatus.CART, new ArrayList<>());

        testOrderDTO = new OrderDTO();
        testOrderDTO.setId(orderId);
        testOrderDTO.setUserEmail(testEmail);
        testOrderDTO.setStatus(OrderStatus.CART);
        testOrderDTO.setPrice(new BigDecimal("50.00"));
    }

    // ─── getCart ───────────────────────────────────────────────────────────────

    @Test
    void getCart_WhenCartExists_ShouldReturnMappedDTO() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        OrderDTO result = orderService.getCart(testEmail);

        assertThat(result).isEqualTo(testOrderDTO);
    }

    @Test
    void getCart_WhenNoCart_ShouldReturnEmptyCartDTO() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.empty());

        OrderDTO result = orderService.getCart(testEmail);

        assertThat(result.getUserEmail()).isEqualTo(testEmail);
        assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getBookItems()).isEmpty();
    }

    // ─── addBookToCart ─────────────────────────────────────────────────────────

    @Test
    void addBookToCart_WhenCartExistsAndBookIsNew_ShouldAddNewItem() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(testBook));
        when(orderRepository.save(testCart)).thenReturn(testCart);
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        orderService.addBookToCart(testEmail, bookId);

        assertThat(testCart.getBookItems()).hasSize(1);
        assertThat(testCart.getBookItems().get(0).getBook()).isEqualTo(testBook);
        assertThat(testCart.getBookItems().get(0).getQuantity()).isEqualTo(1);
    }

    @Test
    void addBookToCart_WhenBookAlreadyInCart_ShouldIncrementQuantity() {
        BookItem existingItem = new BookItem(UUID.randomUUID(), testCart, testBook, 1);
        testCart.getBookItems().add(existingItem);
        testCart.setPrice(new BigDecimal("50.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(testBook));
        when(orderRepository.save(testCart)).thenReturn(testCart);
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        orderService.addBookToCart(testEmail, bookId);

        assertThat(existingItem.getQuantity()).isEqualTo(2);
    }

    @Test
    void addBookToCart_WhenNoCart_ShouldCreateCartAndAddBook() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any(Order.class))).thenReturn(testCart);
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(testBook));
        when(mapper.mapToDTO(any(Order.class))).thenReturn(testOrderDTO);

        orderService.addBookToCart(testEmail, bookId);

        verify(userRepository).findByEmail(testEmail);
        verify(orderRepository, atLeast(2)).save(any(Order.class));
    }

    @Test
    void addBookToCart_WhenBookNotFound_ShouldThrowNotFoundException() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.addBookToCart(testEmail, bookId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.book.notfound");
    }

    // ─── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_WhenExists_ShouldReturnOrderDTO() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        OrderDTO result = orderService.getById(orderId);

        assertThat(result).isEqualTo(testOrderDTO);
    }

    @Test
    void getById_WhenNotFound_ShouldThrowNotFoundException() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getById(orderId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.order.notfound");
    }

    // ─── getOrdersByUser ───────────────────────────────────────────────────────

    @Test
    void getOrdersByUser_ShouldReturnPageOfOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(List.of(testCart));
        when(orderRepository.findAllByUserEmail(testEmail, pageable)).thenReturn(orderPage);
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        Page<OrderDTO> result = orderService.getOrdersByUser(testEmail, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(testOrderDTO);
    }

    // ─── getAllOrders ──────────────────────────────────────────────────────────

    @Test
    void getAllOrders_ShouldReturnPageOfOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(List.of(testCart));
        when(orderRepository.findAll(pageable)).thenReturn(orderPage);
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        Page<OrderDTO> result = orderService.getAllOrders(pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    // ─── getFilteredOrders ─────────────────────────────────────────────────────

    @Test
    void getFilteredOrders_ShouldReturnFilteredPage() {
        Pageable pageable = PageRequest.of(0, 10);
        OrderFilter filter = new OrderFilter();
        Page<Order> orderPage = new PageImpl<>(List.of(testCart));
        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(orderPage);
        when(mapper.mapToDTO(testCart)).thenReturn(testOrderDTO);

        Page<OrderDTO> result = orderService.getFilteredOrders(filter, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    // ─── cancelOrder ───────────────────────────────────────────────────────────

    @Test
    void cancelOrder_WhenPaid_ShouldRefundAndCancelOrder() {
        testCart.setStatus(OrderStatus.PAID);
        testCart.setPrice(new BigDecimal("50.00"));
        testUser.setBalance(new BigDecimal("100.00"));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        orderService.cancelOrder(orderId);

        assertThat(testCart.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(testUser.getBalance()).isEqualByComparingTo("150.00");
        verify(userRepository).save(testUser);
        verify(orderRepository).save(testCart);
    }

    @Test
    void cancelOrder_WhenCart_ShouldCancelWithoutRefund() {
        testCart.setStatus(OrderStatus.CART);
        testUser.setBalance(new BigDecimal("100.00"));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        orderService.cancelOrder(orderId);

        assertThat(testCart.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(testUser.getBalance()).isEqualByComparingTo("100.00");
        verify(userRepository, never()).save(testUser);
    }

    @Test
    void cancelOrder_WhenAlreadyCancelled_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.cancel.impossible");
    }

    @Test
    void cancelOrder_WhenCompleted_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.COMPLETED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.cancel.impossible");
    }

    // ─── cancelOrderAsClient ───────────────────────────────────────────────────

    @Test
    void cancelOrderAsClient_WhenPaid_ShouldRefundAndCancel() {
        testCart.setStatus(OrderStatus.PAID);
        testCart.setPrice(new BigDecimal("50.00"));
        testUser.setBalance(new BigDecimal("100.00"));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        orderService.cancelOrderAsClient(orderId);

        assertThat(testCart.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(testUser.getBalance()).isEqualByComparingTo("150.00");
        verify(userRepository).save(testUser);
    }

    @Test
    void cancelOrderAsClient_WhenShipped_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.SHIPPED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.cancelOrderAsClient(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.cancel.shipped");
    }

    @Test
    void cancelOrderAsClient_WhenCompleted_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.COMPLETED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.cancelOrderAsClient(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.cancel.shipped");
    }

    @Test
    void cancelOrderAsClient_WhenAlreadyCancelled_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.cancelOrderAsClient(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.cancel.shipped");
    }

    // ─── updateOrderStatus ─────────────────────────────────────────────────────

    @Test
    void updateOrderStatus_WhenOrderIsActive_ShouldUpdateStatus() {
        testCart.setStatus(OrderStatus.PAID);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        orderService.updateOrderStatus(orderId, OrderStatus.SHIPPED);

        assertThat(testCart.getStatus()).isEqualTo(OrderStatus.SHIPPED);
        verify(orderRepository).save(testCart);
    }

    @Test
    void updateOrderStatus_WhenOrderIsCancelled_ShouldThrowIllegalStateException() {
        testCart.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.updateOrderStatus(orderId, OrderStatus.SHIPPED))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.order.status.cancelled");
    }

    // ─── deleteOrder ───────────────────────────────────────────────────────────

    @Test
    void deleteOrder_ShouldCallRepositoryDeleteById() {
        doNothing().when(orderRepository).deleteById(orderId);

        orderService.deleteOrder(orderId);

        verify(orderRepository).deleteById(orderId);
    }

    // ─── checkoutCart ──────────────────────────────────────────────────────────

    @Test
    void checkoutCart_WhenSufficientBalance_ShouldDeductAndMarkPaid() {
        BookItem item = new BookItem(UUID.randomUUID(), testCart, testBook, 1);
        testCart.getBookItems().add(item);
        testCart.setPrice(new BigDecimal("50.00"));
        testUser.setBalance(new BigDecimal("200.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        orderService.checkoutCart(testEmail);

        assertThat(testCart.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(testUser.getBalance()).isEqualByComparingTo("150.00");
        verify(userRepository).save(testUser);
        verify(orderRepository).save(testCart);
    }

    @Test
    void checkoutCart_WhenCartIsEmpty_ShouldThrowIllegalStateException() {
        testCart.setBookItems(new ArrayList<>());
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.checkoutCart(testEmail))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Ваш кошик порожній");
    }

    @Test
    void checkoutCart_WhenInsufficientBalance_ShouldThrowIllegalStateException() {
        BookItem item = new BookItem(UUID.randomUUID(), testCart, testBook, 1);
        testCart.getBookItems().add(item);
        testCart.setPrice(new BigDecimal("500.00"));
        testUser.setBalance(new BigDecimal("10.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.checkoutCart(testEmail))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("error.balance.massage");
    }

    @Test
    void checkoutCart_WhenCartNotFound_ShouldThrowNotFoundException() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.checkoutCart(testEmail))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.cart.notfound");
    }

    // ─── removeBookFromCart ────────────────────────────────────────────────────

    @Test
    void removeBookFromCart_WhenBookExists_ShouldRemoveAndUpdatePrice() {
        BookItem item = new BookItem(UUID.randomUUID(), testCart, testBook, 2);
        testCart.getBookItems().add(item);
        testCart.setPrice(new BigDecimal("100.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        orderService.removeBookFromCart(testEmail, bookId);

        assertThat(testCart.getBookItems()).isEmpty();
        assertThat(testCart.getPrice()).isEqualByComparingTo("0.00");
        verify(orderRepository).save(testCart);
    }

    @Test
    void removeBookFromCart_WhenCartNotFound_ShouldThrowNotFoundException() {
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.removeBookFromCart(testEmail, bookId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.cart.notfound");
    }

    @Test
    void removeBookFromCart_WhenBookNotInCart_ShouldThrowNotFoundException() {
        UUID otherBookId = UUID.randomUUID();
        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        assertThatThrownBy(() -> orderService.removeBookFromCart(testEmail, otherBookId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("error.book.notfound");
    }

    // ─── decreaseBookQuantity ──────────────────────────────────────────────────

    @Test
    void decreaseBookQuantity_WhenQuantityGreaterThanOne_ShouldDecrementAndUpdatePrice() {
        BookItem item = new BookItem(UUID.randomUUID(), testCart, testBook, 3);
        testCart.getBookItems().add(item);
        testCart.setPrice(new BigDecimal("150.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        orderService.decreaseBookQuantity(testEmail, bookId);

        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(testCart.getPrice()).isEqualByComparingTo("100.00");
        verify(orderRepository).save(testCart);
    }

    @Test
    void decreaseBookQuantity_WhenQuantityIsOne_ShouldRemoveItemFromCart() {
        BookItem item = new BookItem(UUID.randomUUID(), testCart, testBook, 1);
        testCart.getBookItems().add(item);
        testCart.setPrice(new BigDecimal("50.00"));

        when(orderRepository.findByUserEmailAndStatus(testEmail, OrderStatus.CART))
                .thenReturn(Optional.of(testCart));

        orderService.decreaseBookQuantity(testEmail, bookId);

        assertThat(testCart.getBookItems()).isEmpty();
    }

    // ─── isOrderOwner ──────────────────────────────────────────────────────────

    @Test
    void isOrderOwner_WhenUserOwnsOrder_ShouldReturnTrue() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        boolean result = orderService.isOrderOwner(orderId, userId);

        assertThat(result).isTrue();
    }

    @Test
    void isOrderOwner_WhenUserDoesNotOwnOrder_ShouldReturnFalse() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testCart));

        boolean result = orderService.isOrderOwner(orderId, UUID.randomUUID());

        assertThat(result).isFalse();
    }

    @Test
    void isOrderOwner_WhenOrderNotFound_ShouldReturnFalse() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        boolean result = orderService.isOrderOwner(orderId, userId);

        assertThat(result).isFalse();
    }
}
