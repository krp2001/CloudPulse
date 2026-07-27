package com.cloudpulse.monitor;

import org.junit.jupiter.api.Test;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class HttpMonitorCreatorTest {
    @Test
    void createMonitor_returnsHttpServiceMonitor() {
        HttpServiceMonitor httpServiceMonitor = new HttpServiceMonitor(Collections.emptyList());
        HttpMonitorCreator creator = new HttpMonitorCreator(httpServiceMonitor);
        ServiceMonitor monitor = creator.createMonitor();
        assertInstanceOf(HttpServiceMonitor.class, monitor);
    }
}