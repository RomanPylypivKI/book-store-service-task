package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.security.JwtService;
import com.epam.rd.autocode.spring.project.service.security.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @MockBean
    private UserService userService;

    private OrderDTO sampleOrder;
    private final UUID testOrderId = UUID.randomUUID();
    private final UUID testBookId = UUID.randomUUID();
    private final String testUsername = "testUser";

    @BeforeEach
    void setUp() {
        sampleOrder = new OrderDTO();
        sampleOrder.setId(testOrderId);
        sampleOrder.setStatus(OrderStatus.CART);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:read")
    public void testViewCart() throws Exception {
        when(orderService.getCart(testUsername)).thenReturn(sampleOrder);

        mockMvc.perform(get("/orders/cart"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/cart"))
                .andExpect(model().attribute("cart", sampleOrder));
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testAddToCart() throws Exception {
        mockMvc.perform(post("/orders/cart/add")
                        .with(csrf())
                        .param("bookId", testBookId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        Mockito.verify(orderService).addBookToCart(testUsername, testBookId);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testRemoveFromCart() throws Exception {
        mockMvc.perform(post("/orders/cart/remove")
                        .with(csrf())
                        .param("bookId", testBookId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/cart"));

        Mockito.verify(orderService).removeBookFromCart(testUsername, testBookId);
    }

    @Test
    @WithMockUser(authorities = "order:write")
    public void testGetOrderDetails() throws Exception {
        when(orderService.getById(testOrderId)).thenReturn(sampleOrder);

        mockMvc.perform(get("/orders/" + testOrderId))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/details"))
                .andExpect(model().attribute("order", sampleOrder));
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testCheckout_Success() throws Exception {
        mockMvc.perform(post("/orders/cart/checkout")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("message", "Замовлення успішно оплачено!"));

        Mockito.verify(orderService).checkoutCart(testUsername);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testCheckout_ThrowsIllegalStateException() throws Exception {
        String errorMessage = "Корзина порожня";
        doThrow(new IllegalStateException(errorMessage))
                .when(orderService).checkoutCart(testUsername);

        mockMvc.perform(post("/orders/cart/checkout")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/cart"))
                .andExpect(flash().attribute("errorMessage", errorMessage));
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:read")
    public void testGetOrders() throws Exception {
        Page<OrderDTO> page = new PageImpl<>(Collections.singletonList(sampleOrder));
        when(orderService.getFilteredOrders(any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/orders"))
                .andExpect(model().attributeExists("orderPage"));
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:delete")
    public void testDeleteOrder() throws Exception {
        mockMvc.perform(post("/orders/delete/" + testOrderId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        Mockito.verify(orderService).deleteOrder(testOrderId);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testDecreaseQuantity() throws Exception {
        mockMvc.perform(post("/orders/cart/decrease")
                        .with(csrf())
                        .param("bookId", testBookId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/cart"));

        Mockito.verify(orderService).decreaseBookQuantity(testUsername, testBookId);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = "order:write")
    public void testIncreaseQuantity() throws Exception {
        mockMvc.perform(post("/orders/cart/increase")
                        .with(csrf())
                        .param("bookId", testBookId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/cart"));

        Mockito.verify(orderService).addBookToCart(testUsername, testBookId);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = {"user:write", "user:update"})
    public void testCancelOrderAsManager_Success() throws Exception {
        mockMvc.perform(post("/orders/cancelManage/" + testOrderId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + testOrderId));

        Mockito.verify(orderService).cancelOrder(testOrderId);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = {"user:write", "user:update"})
    public void testCancelOrderAsManager_ThrowsIllegalStateException() throws Exception {
        doThrow(new IllegalStateException("Неможливо скасувати"))
                .when(orderService).cancelOrder(testOrderId);

        mockMvc.perform(post("/orders/cancelManage/" + testOrderId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + testOrderId))
                .andExpect(flash().attribute("error", "Неможливо скасувати"));
    }

    @Test
    @WithMockUser(username = "testUser", authorities = {"user:write", "user:update"})
    public void testUpdateOrderStatus_Success() throws Exception {
        mockMvc.perform(post("/orders/updateStatus/" + testOrderId)
                        .with(csrf())
                        .param("status", OrderStatus.SHIPPED.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + testOrderId));

        Mockito.verify(orderService).updateOrderStatus(testOrderId, OrderStatus.SHIPPED);
    }

    @Test
    @WithMockUser(username = "testUser", authorities = {"user:write", "user:update"})
    public void testUpdateOrderStatus_ThrowsIllegalStateException() throws Exception {
        doThrow(new IllegalStateException("Статус не може бути оновлений"))
                .when(orderService).updateOrderStatus(eq(testOrderId), any(OrderStatus.class));

        mockMvc.perform(post("/orders/updateStatus/" + testOrderId)
                        .with(csrf())
                        .param("status", OrderStatus.SHIPPED.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + testOrderId))
                .andExpect(flash().attribute("error", "Статус не може бути оновлений"));
    }
}