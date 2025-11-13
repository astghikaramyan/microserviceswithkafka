package com.example.resourceprocessor.config;

import com.example.resourceprocessor.tracing.TraceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TraceInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(TraceInterceptor.class);

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request, 
            byte[] body, 
            ClientHttpRequestExecution execution
    ) throws IOException {
        
        String traceId = TraceContext.getCurrentTraceId();
        
        if (traceId != null) {
            request.getHeaders().set(TraceContext.TRACE_ID_HEADER, traceId);
            logger.debug("Propagating trace ID {} to downstream service: {}", traceId, request.getURI());
        } else {
            logger.debug("No trace ID found in current context for request to: {}", request.getURI());
        }
        
        return execution.execute(request, body);
    }
}
