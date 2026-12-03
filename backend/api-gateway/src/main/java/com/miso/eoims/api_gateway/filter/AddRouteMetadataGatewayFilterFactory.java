
package com.miso.eoims.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class AddRouteMetadataGatewayFilterFactory extends AbstractGatewayFilterFactory<AddRouteMetadataGatewayFilterFactory.Config> {

    public AddRouteMetadataGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> {

            ServerHttpRequest request =
                    exchange.getRequest()
                            .mutate()
                            .headers(headers ->
                                    headers.set(
                                            config.getHeaderName(),
                                            config.getHeaderValue()
                                    ))
                            .build();

            return chain.filter(
                    exchange.mutate()
                            .request(request)
                            .build()
            );
        };
    }

    public static class Config {

        private String headerName;
        private String headerValue;

        public String getHeaderName() {
            return headerName;
        }

        public void setHeaderName(String headerName) {
            this.headerName = headerName;
        }

        public String getHeaderValue() {
            return headerValue;
        }

        public void setHeaderValue(String headerValue) {
            this.headerValue = headerValue;
        }
    }
}
