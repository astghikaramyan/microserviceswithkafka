package com.example.resource.response;

import java.util.List;

/**
 * @author jabkevich
 */
public record DeleteResourcesResponse(
        List<Long> ids
) {}
