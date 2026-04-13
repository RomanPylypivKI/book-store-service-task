package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping("cart")
    public String viewCart(Authentication authentication, Model model){
        OrderDTO cart = orderService.getCart(authentication.getName());
        model.addAttribute("cart", cart);
        return "orders/cart";
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/add")
    public  String addToCart(@RequestParam UUID bookId, Authentication authentication){
        orderService.addBookToCart(authentication.getName(), bookId);
        return "redirect:/books";
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/checkout")
    public String checkout(Authentication authentication){
        orderService.checkoutCart(authentication.getName());
        return "redirect:/orders";
    }

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping
    public String getOrders(
            @PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication,
            Model model
            ){
        boolean isClient = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_CLIENT"));
        Page<OrderDTO> orderPage;
        if (isClient){
            orderPage = orderService.getOrdersByUser(authentication.getName(), pageable);
        } else {
            orderPage = orderService.getAllOrders(pageable);
        }
        model.addAttribute("orderPage", orderPage);
        return "orders/orders";
    }

    @PreAuthorize("hasAuthority('order:delete')")
    @PostMapping("/delete/{id}")
        public String deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrder(id);
        return "redirect:/orders";
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam UUID bookId, Authentication authentication) {
        orderService.removeBookFromCart(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

    @PostMapping("/cart/decrease")
    public String decrease(@RequestParam UUID bookId, Authentication authentication) {
        orderService.decreaseBookQuantity(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

    @PostMapping("/cart/increase")
    public String increase(@RequestParam UUID bookId, Authentication authentication) {
        orderService.addBookToCart(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

}
