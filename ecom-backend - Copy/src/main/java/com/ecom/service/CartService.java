package com.ecom.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.ecom.dto.CartDto.AddToCartRequest;
import com.ecom.dto.CartDto.CartItemResponse;
import com.ecom.dto.CartDto.CartResponse;
import com.ecom.entity.CartItem;
import com.ecom.entity.Product;
import com.ecom.exception.ApiException;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartItemRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public CartService(CartItemRepository cartRepository,
                       ProductRepository productRepository,
                       ProductService productService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        return buildResponse(userId);
    }

    @Transactional
    public CartResponse add(Long userId, AddToCartRequest req) {
        Product product = productService.find(req.productId());

        CartItem item = cartRepository.findByUserIdAndProductId(userId, product.getId())
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setUserId(userId);
                    created.setProductId(product.getId());
                    created.setQuantity(0);
                    return created;
                });

        int newQuantity = item.getQuantity() + req.quantity();
        checkStock(product, newQuantity);

        item.setQuantity(newQuantity);
        cartRepository.save(item);
        return buildResponse(userId);
    }

    @Transactional
    public CartResponse updateQuantity(Long userId, Long productId, int quantity) {
        CartItem item = cartRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ApiException(NOT_FOUND, "Item not found in cart"));

        checkStock(productService.find(productId), quantity);

        item.setQuantity(quantity);
        cartRepository.save(item);
        return buildResponse(userId);
    }

    @Transactional
    public CartResponse remove(Long userId, Long productId) {
        cartRepository.deleteByUserIdAndProductId(userId, productId);
        return buildResponse(userId);
    }

    private void checkStock(Product product, int quantity) {
        if (quantity > product.getQuantity()) {
            throw new ApiException(BAD_REQUEST,
                    "Only " + product.getQuantity() + " item(s) available for " + product.getName());
        }
    }

    private CartResponse buildResponse(Long userId) {
        List<CartItem> items = cartRepository.findByUserIdOrderByIdAsc(userId);

        Map<Long, Product> products = productRepository
                .findAllById(items.stream().map(CartItem::getProductId).toList())
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        List<CartItemResponse> responseItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem ci : items) {
            Product p = products.get(ci.getProductId());
            if (p == null) {
                continue; // product delete ho chuka hai
            }
            BigDecimal unitPrice = p.calculateFinalPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));
            total = total.add(lineTotal);

            responseItems.add(new CartItemResponse(
                    p.getId(), p.getName(), p.getImage(), unitPrice,
                    ci.getQuantity(), p.getQuantity(), lineTotal));
        }

        return new CartResponse(responseItems, responseItems.size(), total);
    }
}
