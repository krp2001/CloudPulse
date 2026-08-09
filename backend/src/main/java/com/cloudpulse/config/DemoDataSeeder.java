package com.cloudpulse.config;

import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.MonitorType;
import com.cloudpulse.repository.MonitoredServiceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Registers the three demo services on first startup so the dashboard isn't empty.
 * Skipped once any service exists, so it never overwrites data an operator has edited.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final MonitoredServiceRepository serviceRepository;
    private final String standardUrl;
    private final String legacyUrl;
    private final String flakyUrl;

    public DemoDataSeeder(MonitoredServiceRepository serviceRepository,
                           @Value("${cloudpulse.demo.standard-url:http://localhost:8081/health}") String standardUrl,
                           @Value("${cloudpulse.demo.legacy-url:http://localhost:8082/health}") String legacyUrl,
                           @Value("${cloudpulse.demo.flaky-url:http://localhost:8083/health}") String flakyUrl) {
        this.serviceRepository = serviceRepository;
        this.standardUrl = standardUrl;
        this.legacyUrl = legacyUrl;
        this.flakyUrl = flakyUrl;
    }

    @Override
    public void run(String... args) {
        if (serviceRepository.count() > 0) {
            return;
        }

        serviceRepository.save(new MonitoredService("Demo Standard", standardUrl, MonitorType.HTTP));
        serviceRepository.save(new MonitoredService("Demo Legacy", legacyUrl, MonitorType.HTTP));
        serviceRepository.save(new MonitoredService("Demo Flaky", flakyUrl, MonitorType.HTTP));
    }
}
