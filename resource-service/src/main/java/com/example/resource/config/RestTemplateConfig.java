package com.example.resource.config;

import com.example.resource.tracing.TraceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

/**
 * Configuration for RestTemplate with trace interceptor
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(TraceInterceptor traceInterceptor) {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(Collections.singletonList(traceInterceptor));
        return restTemplate;
    }
}