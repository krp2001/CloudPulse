package com.cloudpulse.monitor;

import com.cloudpulse.adapter.HealthResponseAdapter;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Component
public class HttpServiceMonitor implements ServiceMonitor {

    private static final Logger log = LoggerFactory.getLogger(HttpServiceMonitor.class);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    private final HttpClient httpClient;
    private final List<HealthResponseAdapter> adapters;

    public HttpServiceMonitor(List<HealthResponseAdapter> adapters) {
        this.adapters = adapters;
        this.httpClient = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
    }

    @Override
    public HealthCheckResult check(MonitoredService service) {
        long start = System.nanoTime();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(service.getHealthUrl()))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            String body = response.body();
            HealthResponseAdapter adapter = pickAdapter(body);

            return adapter.adapt(body, response.statusCode(), elapsedMs);

        } catch (Exception e) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            log.warn("Health check failed for service '{}' at {}: {}",
                    service.getName(), service.getHealthUrl(), e.getMessage());
            return new HealthCheckResult(false, 0, elapsedMs,
                    "Request failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private HealthResponseAdapter pickAdapter(String body) {
        return adapters.stream()
                .filter(a -> a.supports(body))
                .findFirst()
                .orElseGet(() -> adapters.isEmpty() ? failClosedAdapter() : adapters.get(0));
    }

    private HealthResponseAdapter failClosedAdapter() {
        return new HealthResponseAdapter() {
            @Override
            public HealthCheckResult adapt(String rawResponse, int httpStatus, long responseTimeMs) {
                return new HealthCheckResult(false, httpStatus, responseTimeMs, "No adapter available");
            }

            @Override
            public boolean supports(String rawResponse) {
                return false;
            }
        };
    }
}