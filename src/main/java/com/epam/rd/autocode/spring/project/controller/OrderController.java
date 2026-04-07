package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getOrders(
            @RequestParam(required = false) String clientEmail,
            @RequestParam(required = false) String employeeEmail,
            @AuthenticationPrincipal UserDetails userDetails){
        boolean isClient = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENT"));
        if(isClient) return ResponseEntity.ok(orderService.getOrdersByClient(userDetails.getUsername()));
        if(clientEmail != null) return ResponseEntity.ok(orderService.getOrdersByClient(clientEmail));
        if(employeeEmail != null) return ResponseEntity.ok(orderService.getOrdersByEmployee(employeeEmail));
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping
    public ResponseEntity<OrderDTO> addOrder(@Valid @RequestBody OrderDTO orderDTO,
                                             @AuthenticationPrincipal UserDetails userDetails){
        boolean isClient = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENT"));
        String clientEmail;
        if(isClient) clientEmail = userDetails.getUsername();
        else clientEmail = orderDTO.getClientEmail();
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addOrder(orderDTO, clientEmail));
    }

}
