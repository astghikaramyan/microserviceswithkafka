package com.example.apigateway.filter;

import com.example.apigateway.tracing.TraceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.util.context.Context;

import java.util.List;

@Component
public class TraceGatewayFilterFactory extends AbstractGatewayFilterFactory<TraceGatewayFilterFactory.Config> {

    private static final Logger logger = LoggerFactory.getLogger(TraceGatewayFilterFactory.class);

    public TraceGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            ServerHttpResponse response = exchange.getResponse();

            String traceId = extractOrGenerateTraceId(request);

            TraceContext.setTraceId(traceId);

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header(TraceContext.TRACE_ID_HEADER, traceId)
                    .build();

            logger.info("Processing request with trace ID: {} - Method: {} URL: {}", 
                       traceId, request.getMethod(), request.getURI());

            return chain.filter(exchange.mutate().request(mutatedRequest).build())
                    .contextWrite(Context.of(TraceContext.TRACE_ID_MDC_KEY, traceId))
                    .doFinally(signalType -> {
                        logger.info("Completed request with trace ID: {} - Status: {}", traceId, response.getStatusCode());
                        TraceContext.clearTraceId();
                    });
        };
    }

    private String extractOrGenerateTraceId(ServerHttpRequest request) {
        List<String> traceHeaders = request.getHeaders().get(TraceContext.TRACE_ID_HEADER);
        
        if (traceHeaders != null && !traceHeaders.isEmpty()) {
            String existingTraceId = traceHeaders.get(0);
            logger.debug("Using existing trace ID: {}", existingTraceId);
            return existingTraceId;
        }
        
        String newTraceId = TraceContext.generateTraceId();
        logger.debug("Generated new trace ID: {}", newTraceId);
        return newTraceId;
    }

    public static class Config {}
}
