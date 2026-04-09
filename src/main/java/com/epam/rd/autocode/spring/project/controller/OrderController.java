package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getOrders(
            @RequestParam(required = false) String email,
            @AuthenticationPrincipal UserDetails userDetails){
        boolean isClient = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENT"));
        if(isClient) return ResponseEntity.ok(orderService.getOrdersByUser(userDetails.getUsername()));
        if(email != null) return ResponseEntity.ok(orderService.getOrdersByUser(email));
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
        else clientEmail = orderDTO.getUserEmail();
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addOrder(orderDTO, clientEmail));
    }

    @PreAuthorize("hasAuthority('order:delete')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id){
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

}
