
package com.miso.eoims.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID =
            "X-Correlation-ID";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String existingId = exchange.getRequest()
                .getHeaders()
                .getFirst(CORRELATION_ID);

        final String correlationId =
                (existingId == null || existingId.isBlank())
                        ? UUID.randomUUID().toString()
                        : existingId;

        ServerHttpRequest request =
                exchange.getRequest()
                        .mutate()
                        .headers(headers ->
                                headers.set(CORRELATION_ID, correlationId))
                        .build();

        exchange.getResponse()
                .getHeaders()
                .set(CORRELATION_ID, correlationId);

        return chain.filter(
                exchange.mutate()
                        .request(request)
                        .build()
        );
    }

    @Override
    public int getOrder() {
        return -2;
    }
}
