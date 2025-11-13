package com.example.resourceprocessor.tracing;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
public class TraceContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_MDC_KEY = "traceId";

    public static String generateTraceId() {
        return UUID.randomUUID().toString();
    }

    public static void setTraceId(String traceId) {
        if (traceId != null && !traceId.isEmpty()) {
            MDC.put(TRACE_ID_MDC_KEY, traceId);
        }
    }

    public static String getCurrentTraceId() {
        return MDC.get(TRACE_ID_MDC_KEY);
    }

    public static void clearTraceId() {
        MDC.remove(TRACE_ID_MDC_KEY);
    }

    public static void setTraceIdFromHeader(String headerValue) {
        if (headerValue != null && !headerValue.isEmpty()) {
            setTraceId(headerValue);
        }
    }
}
