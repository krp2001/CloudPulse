package com.cloudpulse.controller;

import com.cloudpulse.model.MonitorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * checkIntervalSeconds is optional: omit it to keep the default (create) or leave the
 * existing value unchanged (update). When present it must be one of
 * {@link ServiceController#ALLOWED_CHECK_INTERVALS_SECONDS}.
 * expectedKeyword is required when monitorType is KEYWORD and ignored otherwise.
 */
public record RegisterServiceRequest(
        @NotBlank String name,
        @NotBlank String healthUrl,
        @NotNull MonitorType monitorType,
        Long checkIntervalSeconds,
        String expectedKeyword) {

    public RegisterServiceRequest(String name, String healthUrl, MonitorType monitorType) {
        this(name, healthUrl, monitorType, null, null);
    }

    public RegisterServiceRequest(String name, String healthUrl, MonitorType monitorType, Long checkIntervalSeconds) {
        this(name, healthUrl, monitorType, checkIntervalSeconds, null);
    }
}
