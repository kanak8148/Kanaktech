package com.ecom.controller;

import com.ecom.dto.CartDto.AddToCartRequest;
import com.ecom.dto.CartDto.CartResponse;
import com.ecom.dto.CartDto.UpdateQuantityRequest;
import com.ecom.security.AuthUser;
import com.ecom.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal AuthUser user) {
        return cartService.getCart(user.id());
    }

    @PostMapping
    public CartResponse add(@AuthenticationPrincipal AuthUser user,
                            @Valid @RequestBody AddToCartRequest req) {
        return cartService.add(user.id(), req);
    }

    @PutMapping("/{productId}")
    public CartResponse updateQuantity(@AuthenticationPrincipal AuthUser user,
                                       @PathVariable Long productId,
                                       @Valid @RequestBody UpdateQuantityRequest req) {
        return cartService.updateQuantity(user.id(), productId, req.quantity());
    }

    @DeleteMapping("/{productId}")
    public CartResponse remove(@AuthenticationPrincipal AuthUser user,
                               @PathVariable Long productId) {
        return cartService.remove(user.id(), productId);
    }
}
