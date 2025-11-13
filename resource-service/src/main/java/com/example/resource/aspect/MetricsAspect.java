package com.example.resource.aspect;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * @author jabkevich
 */
@Aspect
@Component
public class MetricsAspect {

    private final Counter requestCounter;
    private final Counter errorCounter;
    private final Timer requestTimer;
    private final Counter slowRequestCounter;

    @Autowired
    public MetricsAspect(MeterRegistry meterRegistry) {
        this.requestCounter = Counter.builder("resource_service_requests_total")
                .description("Total number of requests to resource service")
                .tag("service", "resource-service")
                .register(meterRegistry);

        this.errorCounter = Counter.builder("resource_service_errors_total")
                .description("Total number of failed requests to resource service")
                .tag("service", "resource-service")
                .register(meterRegistry);

        this.requestTimer = Timer.builder("resource_service_request_duration_seconds")
                .description("Request duration in seconds")
                .tag("service", "resource-service")
                .register(meterRegistry);

        this.slowRequestCounter = Counter.builder("resource_service_slow_requests_total")
                .description("Total number of slow requests (>2 seconds)")
                .tag("service", "resource-service")
                .register(meterRegistry);
    }

    @Around("execution(* com.example.resource.controller.ResourceController.*(..))")
    public Object measureRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        requestCounter.increment();

        Timer.Sample sample = Timer.start();
        try {
            Object result = joinPoint.proceed();

            if (result instanceof ResponseEntity) {
                ResponseEntity<?> response = (ResponseEntity<?>) result;
                if (response.getStatusCode().isError()) {
                    errorCounter.increment();
                }
            }
            
            return result;
        } catch (Exception e) {
            errorCounter.increment();
            throw e;
        } finally {
            double duration = sample.stop(requestTimer);
            if (duration > 2.0) {
                slowRequestCounter.increment();
            }
        }
    }
}
