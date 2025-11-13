package com.example.resource.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author jabkevich
 */
public record DeleteResourcesRequest(
        @Pattern(regexp = "^\\d+(,\\d+)*$", message = "Must be comma-separated IDs")
        @Size(max = 200, message = "Query string too long")
        String ids
) {}
