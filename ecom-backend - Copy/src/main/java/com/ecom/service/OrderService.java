package com.ecom.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.ecom.dto.OrderDto.CheckoutRequest;
import com.ecom.dto.OrderDto.OrderItemResponse;
import com.ecom.dto.OrderDto.OrderResponse;
import com.ecom.entity.CartItem;
import com.ecom.entity.CustomerOrder;
import com.ecom.entity.OrderItem;
import com.ecom.entity.Product;
import com.ecom.exception.ApiException;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CustomerOrderRepository;
import com.ecom.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CartItemRepository cartRepository;
    private final ProductRepository productRepository;
    private final CustomerOrderRepository orderRepository;

    public OrderService(CartItemRepository cartRepository,
                        ProductRepository productRepository,
                        CustomerOrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Cart ke items se order banata hai. Stock kam karta hai, cart khaali karta hai.
     * Poora kaam ek transaction mein hai: kuch fail hua to sab rollback.
     */
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest req) {
        List<CartItem> cartItems = cartRepository.findByUserIdOrderByIdAsc(userId);
        if (cartItems.isEmpty()) {
            throw new ApiException(BAD_REQUEST, "Your cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUserId(userId);
        order.setFullName(req.fullName().trim());
        order.setMobile(req.mobile());
        order.setAddress(req.address().trim());
        order.setCity(req.city().trim());
        order.setPincode(req.pincode());
        order.setPaymentMethod(req.paymentMethod().trim());
        order.setStatus("PLACED");

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem ci : cartItems) {
            // Pessimistic lock: do users ek saath last stock na le jaayein
            Product product = productRepository.findByIdForUpdate(ci.getProductId())
                    .orElseThrow(() -> new ApiException(NOT_FOUND, "Product not found"));

            if (ci.getQuantity() > product.getQuantity()) {
                throw new ApiException(BAD_REQUEST, "Insufficient stock for " + product.getName());
            }
            product.setQuantity(product.getQuantity() - ci.getQuantity());

            BigDecimal unitPrice = product.calculateFinalPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(unitPrice);
            item.setQuantity(ci.getQuantity());
            item.setTotal(lineTotal);
            order.addItem(item);

            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);
        CustomerOrder saved = orderRepository.save(order);

        cartRepository.deleteByUserId(userId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders(Long userId) {
        return orderRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(OrderService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException(NOT_FOUND, "Order not found"));
        // Dusre user ka order dekhne par bhi "not found" hi milega (info leak nahi)
        if (!order.getUserId().equals(userId)) {
            throw new ApiException(NOT_FOUND, "Order not found");
        }
        return toResponse(order);
    }

    public static OrderResponse toResponse(CustomerOrder o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(), i.getProductName(), i.getPrice(), i.getQuantity(), i.getTotal()))
                .toList();

        return new OrderResponse(
                o.getId(),
                o.getFullName(),
                o.getMobile(),
                o.getAddress(),
                o.getCity(),
                o.getPincode(),
                o.getPaymentMethod(),
                o.getTotalAmount(),
                o.getStatus(),
                o.getCreatedDatetime(),
                items);
    }
}
