package com.cloudpulse.scheduler;

import com.cloudpulse.command.RunHealthCheckCommand;
import com.cloudpulse.model.MonitorType;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.monitor.HttpMonitorCreator;
import com.cloudpulse.monitor.MockMonitorCreator;
import com.cloudpulse.monitor.ServiceMonitor;
import com.cloudpulse.repository.MonitoredServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class HealthCheckSchedulerTest {

    private MonitoredServiceRepository serviceRepository;
    private HttpMonitorCreator httpMonitorCreator;
    private MockMonitorCreator mockMonitorCreator;
    private RunHealthCheckCommandFactory commandFactory;
    private HealthCheckScheduler scheduler;

    @BeforeEach
    void setUp() {
        serviceRepository = mock(MonitoredServiceRepository.class);
        httpMonitorCreator = mock(HttpMonitorCreator.class);
        mockMonitorCreator = mock(MockMonitorCreator.class);
        commandFactory = mock(RunHealthCheckCommandFactory.class);

        when(mockMonitorCreator.createMonitor()).thenReturn(mock(ServiceMonitor.class));
        when(httpMonitorCreator.createMonitor()).thenReturn(mock(ServiceMonitor.class));

        scheduler = new HealthCheckScheduler(
                serviceRepository, httpMonitorCreator, mockMonitorCreator, commandFactory);
    }

    private MonitoredService mockService(String name) {
        return new MonitoredService(name, "http://localhost:8081/health", MonitorType.MOCK);
    }

    @Test
    void runScheduledChecks_queriesOnlyEnabledServices() {
        when(serviceRepository.findByEnabledTrue()).thenReturn(List.of(mockService("Payment")));
        when(commandFactory.create(any(), any())).thenReturn(mock(RunHealthCheckCommand.class));

        scheduler.runScheduledChecks();

        verify(serviceRepository).findByEnabledTrue();
        verify(serviceRepository, never()).findAll();
    }

    @Test
    void runScheduledChecks_buildsOneCommandPerEnabledService() {
        List<MonitoredService> enabledServices =
                List.of(mockService("Payment"), mockService("Auth"), mockService("Inventory"));
        when(serviceRepository.findByEnabledTrue()).thenReturn(enabledServices);

        RunHealthCheckCommand command1 = mock(RunHealthCheckCommand.class);
        RunHealthCheckCommand command2 = mock(RunHealthCheckCommand.class);
        RunHealthCheckCommand command3 = mock(RunHealthCheckCommand.class);
        when(commandFactory.create(eq(enabledServices.get(0)), any())).thenReturn(command1);
        when(commandFactory.create(eq(enabledServices.get(1)), any())).thenReturn(command2);
        when(commandFactory.create(eq(enabledServices.get(2)), any())).thenReturn(command3);

        scheduler.runScheduledChecks();

        verify(commandFactory, times(3)).create(any(), any());
        verify(command1).execute();
        verify(command2).execute();
        verify(command3).execute();
    }

    @Test
    void runScheduledChecks_oneServiceFailureDoesNotStopTheRest() {
        MonitoredService failing = mockService("Payment");
        MonitoredService healthy = mockService("Auth");
        when(serviceRepository.findByEnabledTrue()).thenReturn(List.of(failing, healthy));

        RunHealthCheckCommand failingCommand = mock(RunHealthCheckCommand.class);
        RunHealthCheckCommand healthyCommand = mock(RunHealthCheckCommand.class);
        doThrow(new RuntimeException("boom")).when(failingCommand).execute();

        when(commandFactory.create(eq(failing), any())).thenReturn(failingCommand);
        when(commandFactory.create(eq(healthy), any())).thenReturn(healthyCommand);

        scheduler.runScheduledChecks();

        verify(failingCommand).execute();
        verify(healthyCommand).execute();
    }
}