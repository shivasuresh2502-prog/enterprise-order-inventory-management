package com.miso.eoims.order_service.integration.inventory;

import com.miso.eoims.order_service.integration.auth.AuthServiceClient;
import com.miso.eoims.order_service.integration.exception.ExternalServiceException;
import com.miso.eoims.order_service.entity.Order;
import com.miso.eoims.order_service.entity.OrderItem;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class InventoryServiceClient {

    private final RestClient restClient;
    private final AuthServiceClient authServiceClient;

    public InventoryServiceClient(
            RestClient.Builder builder,
            AuthServiceClient authServiceClient,

            @Value("${services.inventory.base-url}")
            String inventoryBaseUrl
    ) {

        this.restClient = builder
                .baseUrl(inventoryBaseUrl)
                .build();

        this.authServiceClient = authServiceClient;
    }

    public void reserveInventory(Order order) {

        String serviceToken = authServiceClient.getAccessToken();

        List<InventoryReservationItemRequest> items =
                order.getItems()
                        .stream()
                        .map(this::mapToRequest)
                        .toList();

        InventoryReservationRequest request =
                new InventoryReservationRequest(
                        order.getId(),
                        items
                );

        try {

            restClient
                    .post()
                    .uri("/api/inventory/reservations")
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + serviceToken
                    )
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Inventory reservation failed: " +
                            exception.getMessage(),
                    exception
            );
        }
    }

    private InventoryReservationItemRequest mapToRequest(
            OrderItem orderItem
    ) {

        return new InventoryReservationItemRequest(
                orderItem.getProductId(),
                Math.toIntExact(orderItem.getQuantity())
        );
    }
}