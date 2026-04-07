package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping("/client/{email}")
    public ResponseEntity<List<OrderDTO>> getByClient(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getOrdersByClient(email));
    }

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping("/employee/{email}")
    public ResponseEntity<List<OrderDTO>> getByEmployee(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getOrdersByEmployee(email));
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping
    public ResponseEntity<OrderDTO> addOrder(@Valid @RequestBody OrderDTO order){
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addOrder(order));
    }

}
