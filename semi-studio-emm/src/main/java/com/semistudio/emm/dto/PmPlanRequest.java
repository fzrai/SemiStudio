package com.semistudio.emm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PmPlanRequest {

    @NotBlank(message = "planName is required")
    private String planName;

    @NotBlank(message = "deviceId is required")
    private String deviceId;

    @NotBlank(message = "pmType is required")
    private String pmType;

    private Integer intervalDays;

    private Double intervalUsage;

    private String usageUnit;

    private Integer estimatedDurationMin;

    private String checklist;

    private String requiredParts;

    @NotBlank(message = "skillLevel is required")
    private String skillLevel;
}
