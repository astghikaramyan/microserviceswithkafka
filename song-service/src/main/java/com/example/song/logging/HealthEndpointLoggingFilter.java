package com.example.song.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter to log actuator endpoints calls at DEBUG level to reduce log noise
 */
@Component
@Order(1)
public class HealthEndpointLoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(HealthEndpointLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String requestURI = req.getRequestURI();

        if (requestURI.startsWith("/actuator/")) {
            logger.debug("Actuator endpoint called: {} {}", req.getMethod(), requestURI);
        }

        chain.doFilter(request, response);
    }
}
