package com.ecom.controller;

import com.ecom.dto.OrderDto.CheckoutRequest;
import com.ecom.dto.OrderDto.OrderResponse;
import com.ecom.security.AuthUser;
import com.ecom.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders  -> cart se order banao (checkout)
    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal AuthUser user,
                                                  @Valid @RequestBody CheckoutRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(user.id(), req));
    }

    @GetMapping
    public List<OrderResponse> myOrders(@AuthenticationPrincipal AuthUser user) {
        return orderService.myOrders(user.id());
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return orderService.getOrder(user.id(), id);
    }
}
