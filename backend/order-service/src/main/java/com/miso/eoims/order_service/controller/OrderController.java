package com.miso.eoims.order_service.controller;

import com.miso.eoims.order_service.dto.request.CreateOrderRequest;
import com.miso.eoims.order_service.dto.response.OrderResponse;
import com.miso.eoims.order_service.security.CustomerIdentityResolver;
import com.miso.eoims.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final CustomerIdentityResolver identityResolver;

    public OrderController(
            OrderService orderService,
            CustomerIdentityResolver identityResolver
    ) {
        this.orderService = orderService;
        this.identityResolver = identityResolver;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication
    ) {

        UUID customerId = resolveCustomerId(authentication);

        OrderResponse response =
                orderService.createOrder(customerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {

        UUID customerId = resolveCustomerId(authentication);

        return ResponseEntity.ok(
                orderService.getOrderById(orderId, customerId)
        );
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getCustomerOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination parameters");
        }

        UUID customerId = resolveCustomerId(authentication);

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                orderService.getCustomerOrders(customerId, pageable)
        );
    }

    private UUID resolveCustomerId(Authentication authentication) {

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new IllegalStateException(
                    "JWT authentication is required"
            );
        }

        return identityResolver.resolveCustomerId(jwtAuthentication);
    }
}