package com.cloudpulse.controller;

import com.cloudpulse.model.MonitorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RegisterServiceRequest(
        @NotBlank String name,
        @NotBlank String healthUrl,
        @NotNull MonitorType monitorType,
        @Size(max = 80) String serviceGroup,
        @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags) {

    public RegisterServiceRequest(String name, String healthUrl, MonitorType monitorType) {
        this(name, healthUrl, monitorType, null, List.of());
    }
}
