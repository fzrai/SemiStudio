package com.semistudio.eap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlarmRuleRequest {

    @NotBlank(message = "ruleName is required")
    private String ruleName;

    private String deviceId;

    @NotBlank(message = "itemName is required")
    private String itemName;

    @NotNull(message = "condition is required")
    private String condition;

    private Double threshold;
    private Double thresholdLow;
    private Double thresholdHigh;

    @NotBlank(message = "severity is required")
    private String severity;

    private Integer cooldownSec;
    private String action;
    private Boolean enabled;
}
