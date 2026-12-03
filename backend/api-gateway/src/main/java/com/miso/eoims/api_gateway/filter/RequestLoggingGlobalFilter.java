
package com.miso.eoims.api_gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RequestLoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingGlobalFilter.class);

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();

        String correlationId = exchange.getRequest()
                .getHeaders()
                .getFirst("X-Correlation-ID");

        long startTime = System.nanoTime();

        log.info("Incoming: {} {} | Correlation ID: {}",
                method, path, correlationId);

        return chain.filter(exchange)
                .doFinally(signal -> {
                    long durationMs =
                            (System.nanoTime() - startTime) / 1_000_000;

                    HttpStatusCode status =
                            exchange.getResponse().getStatusCode();

                    log.info(
                            "Completed: {} {} | Status: {} | Duration: {} ms",
                            method, path, status, durationMs
                    );
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
