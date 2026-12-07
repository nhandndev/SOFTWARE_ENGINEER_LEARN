package com.hexagonalmini.order.infrastructure.web;

import com.hexagonalmini.common.ApiErrorResponse;
import com.hexagonalmini.common.AppException;
import com.hexagonalmini.common.ErrorCode;
import com.hexagonalmini.order.application.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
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
