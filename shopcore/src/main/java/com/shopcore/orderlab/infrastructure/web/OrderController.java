package com.shopcore.orderlab.infrastructure.web;

import com.shopcore.common.ApiErrorResponse;
import com.shopcore.common.AppException;
import com.shopcore.common.ErrorCode;
import com.shopcore.orderlab.application.OrderService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("hexagonal-lab")
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping("/checkout")
    public OrderService.CheckoutResult checkout(@RequestBody CheckoutRequest request) {
        return orders.checkout(request.productId(), request.quantity())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @ExceptionHandler(OrderService.InvalidOrder.class)
    public ResponseEntity<ApiErrorResponse> invalidOrder(OrderService.InvalidOrder error) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.builder()
                .code(400)
                .message(error.getMessage())
                .build());
    }

    public record CheckoutRequest(Long productId, Integer quantity) {
    }
}
