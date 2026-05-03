package com.prince.order_service.order_service.controller;


import com.prince.order_service.order_service.dto.OrderRequest;
import com.prince.order_service.order_service.dto.OrderResponse;
import com.prince.order_service.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();
        return auth.getName();
    }
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request
    ) {
        String userEmail = getCurrentUserEmail();
        OrderResponse response =
                orderService.placeOrder(request, userEmail);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders() {
        String userEmail = getCurrentUserEmail();
        return ResponseEntity.ok(
                orderService.getMyOrders(userEmail)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id
    ) {
        String userEmail = getCurrentUserEmail();
        return ResponseEntity.ok(
                orderService.getOrderById(id, userEmail)
        );
    }
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long id
    ) {
        String userEmail = getCurrentUserEmail();
        return ResponseEntity.ok(
                orderService.cancelOrder(id, userEmail)
        );
    }
}
