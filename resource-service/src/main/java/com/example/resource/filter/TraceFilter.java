package com.example.resource.filter;

import com.example.resource.tracing.TraceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


@Component
public class TraceFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(TraceFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, 
            HttpServletResponse response, 
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (shouldSkipTracing(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            String traceId = request.getHeader(TraceContext.TRACE_ID_HEADER);
            
            if (traceId != null && !traceId.isEmpty()) {
                TraceContext.setTraceId(traceId);
                logger.debug("Extracted trace ID {} from request: {} {}", 
                           traceId, request.getMethod(), request.getRequestURI());
            } else {
                traceId = TraceContext.generateTraceId();
                TraceContext.setTraceId(traceId);
                logger.debug("Generated new trace ID {} for request: {} {}", 
                           traceId, request.getMethod(), request.getRequestURI());
            }

            response.setHeader(TraceContext.TRACE_ID_HEADER, traceId);
            
            filterChain.doFilter(request, response);
            
        } finally {
            TraceContext.clearTraceId();
        }
    }

    private boolean shouldSkipTracing(HttpServletRequest request) {
        String requestURI = request.getRequestURI();

        if (requestURI.startsWith("/actuator")) {
            return true;
        }

        if (requestURI.equals("/health") || requestURI.equals("/ping")) {
            return true;
        }

        if (requestURI.equals("/favicon.ico")) {
            return true;
        }
        
        return false;
    }
}
