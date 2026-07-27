package com.cloudpulse.scheduler;

import com.cloudpulse.command.RunHealthCheckCommand;
import com.cloudpulse.model.MonitorType;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.monitor.HttpMonitorCreator;
import com.cloudpulse.monitor.LoggingMonitorDecorator;
import com.cloudpulse.monitor.MockMonitorCreator;
import com.cloudpulse.monitor.MonitorCreator;
import com.cloudpulse.monitor.RetryMonitorDecorator;
import com.cloudpulse.monitor.ServiceMonitor;
import com.cloudpulse.repository.MonitoredServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(prefix = "cloudpulse.scheduler", name = "enabled", havingValue = "true")
public class HealthCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckScheduler.class);

    private final MonitoredServiceRepository serviceRepository;
    private final HttpMonitorCreator httpMonitorCreator;
    private final MockMonitorCreator mockMonitorCreator;
    private final RunHealthCheckCommandFactory commandFactory;

    public HealthCheckScheduler(MonitoredServiceRepository serviceRepository,
                                HttpMonitorCreator httpMonitorCreator,
                                MockMonitorCreator mockMonitorCreator,
                                RunHealthCheckCommandFactory commandFactory) {
        this.serviceRepository = serviceRepository;
        this.httpMonitorCreator = httpMonitorCreator;
        this.mockMonitorCreator = mockMonitorCreator;
        this.commandFactory = commandFactory;
    }

    @Scheduled(
            initialDelayString = "${cloudpulse.scheduler.fixed-delay-ms:15000}",
            fixedDelayString = "${cloudpulse.scheduler.fixed-delay-ms:15000}")
    public void runScheduledChecks() {
        List<MonitoredService> enabledServices = serviceRepository.findByEnabledTrue();
        log.debug("Running scheduled health checks for {} enabled service(s)", enabledServices.size());

        for (MonitoredService service : enabledServices) {
            try {
                checkService(service);
            } catch (Exception e) {
                log.error("Health check failed for service '{}' ({}): {}",
                        service.getName(), service.getId(), e.getMessage(), e);
            }
        }
    }

    private void checkService(MonitoredService service) {
        ServiceMonitor monitor = createDecoratedMonitor(service);
        RunHealthCheckCommand command = commandFactory.create(service, monitor);
        command.execute();
    }

    private ServiceMonitor createDecoratedMonitor(MonitoredService service) {
        MonitorCreator creator = resolveCreator(service.getMonitorType());
        ServiceMonitor baseMonitor = creator.createMonitor();
        return new RetryMonitorDecorator(new LoggingMonitorDecorator(baseMonitor));
    }

    private MonitorCreator resolveCreator(MonitorType monitorType) {
        return switch (monitorType) {
            case HTTP -> httpMonitorCreator;
            case MOCK -> mockMonitorCreator;
        };
    }
}