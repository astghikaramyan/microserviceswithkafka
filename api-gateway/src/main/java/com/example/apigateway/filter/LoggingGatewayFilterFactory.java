package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Component
public class LoggingGatewayFilterFactory extends AbstractGatewayFilterFactory<LoggingGatewayFilterFactory.Config> {

    private static final Logger logger = LoggerFactory.getLogger(LoggingGatewayFilterFactory.class);

    public LoggingGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            ServerHttpResponse response = exchange.getResponse();

            Instant startTime = Instant.now();

            logger.info("=== Incoming Request ===");
            logger.info("Method: {}", request.getMethod());
            logger.info("URL: {}", request.getURI());
            logger.info("Headers: {}", request.getHeaders());
            logger.info("Remote Address: {}", request.getRemoteAddress());

            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                Duration duration = Duration.between(startTime, Instant.now());

                logger.info("=== Outgoing Response ===");
                logger.info("Status: {}", response.getStatusCode());
                logger.info("Headers: {}", response.getHeaders());
                logger.info("Processing Time: {} ms", duration.toMillis());
                logger.info("=========================");
            }));
        };
    }

    public static class Config {
    }
}
