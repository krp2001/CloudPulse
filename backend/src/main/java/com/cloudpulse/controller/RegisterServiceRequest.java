package com.cloudpulse.controller;

import com.cloudpulse.model.MonitorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterServiceRequest(
        @NotBlank String name,
        @NotBlank String healthUrl,
        @NotNull MonitorType monitorType) {
}
