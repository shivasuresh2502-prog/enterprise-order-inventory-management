package com.miso.eoims.order_service.service;

import com.miso.eoims.order_service.dto.request.CreateOrderRequest;
import com.miso.eoims.order_service.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {

    OrderResponse createOrder(
            UUID customerId,
            CreateOrderRequest request
    );

    OrderResponse getOrderById(
            UUID orderId,
            UUID customerId
    );

    Page<OrderResponse> getCustomerOrders(
            UUID customerId,
            Pageable pageable
    );

}