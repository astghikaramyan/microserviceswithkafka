package com.example.resourceprocessor;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author jabkevich
 */
@RestController
@RequestMapping("/e2e")
public class DiscoveryCheckController {
    private final DiscoveryClient discovery;

    public DiscoveryCheckController(DiscoveryClient discovery) {
        this.discovery = discovery;
    }

    @GetMapping("/can-resolve/{id}")
    public ResponseEntity<Map<String, Object>> canResolve(@PathVariable("id") String serviceId) {
        var instances = discovery.getInstances(serviceId);
        boolean ok = instances != null && !instances.isEmpty();
        return ResponseEntity.ok(Map.of(
                "serviceId", serviceId,
                "ok", ok,
                "count", instances == null ? 0 : instances.size()
        ));
    }
}

