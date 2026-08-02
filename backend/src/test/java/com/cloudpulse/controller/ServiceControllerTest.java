package com.cloudpulse.controller;

import com.cloudpulse.model.MonitorType;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Boots the real Spring context (H2 database, real repositories) and drives
 * {@link ServiceController} through MockMvc, matching the style of
 * {@code ProcessingWorkflowIntegrationTest}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "cloudpulse.scheduler.enabled=false")
class ServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MonitoredServiceRepository serviceRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_thenListIncludesIt() throws Exception {
        String body = objectMapper.writeValueAsString(
                new RegisterServiceRequest("Notification", "http://localhost:8083/health", MonitorType.MOCK));

        mockMvc.perform(post("/api/services").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Notification"))
                .andExpect(jsonPath("$.currentStatus").value("UNKNOWN"))
                .andExpect(jsonPath("$.enabled").value(true));

        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Notification')]").exists());
    }

    @Test
    void runCheck_marksServiceHealthy() throws Exception {
        MonitoredService service = serviceRepository.save(
                new MonitoredService("User", "http://localhost:8081/health", MonitorType.MOCK));

        mockMvc.perform(post("/api/services/{id}/check", service.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStatus").value("HEALTHY"));
    }

    @Test
    void runCheck_unknownService_returns404() throws Exception {
        mockMvc.perform(post("/api/services/{id}/check", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void disable_thenEnable_roundTrips() throws Exception {
        MonitoredService service = serviceRepository.save(
                new MonitoredService("Payment", "http://localhost:8082/health", MonitorType.MOCK));

        mockMvc.perform(post("/api/services/{id}/disable", service.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/services/{id}/enable", service.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));
    }
}
