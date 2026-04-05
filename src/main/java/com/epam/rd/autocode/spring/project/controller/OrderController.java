package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/client/{email}")
    public ResponseEntity<List<OrderDTO>> getByClient(@Valid @PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getOrdersByClient(email));
    }

    @GetMapping("/employee/{email}")
    public ResponseEntity<List<OrderDTO>> getByEmployee(@Valid @PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getOrdersByEmployee(email));
    }

    @PostMapping
    public ResponseEntity<OrderDTO> addOrder(@RequestBody OrderDTO order){
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addOrder(order));
    }

}
