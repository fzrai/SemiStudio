package com.semistudio.apc.entity;

import com.semistudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "apc_r2r_run")
public class R2rRun extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "controller_id", nullable = false)
    private Long controllerId;

    @Column(name = "lot_id", nullable = false, length = 64)
    private String lotId;

    @Column(name = "wafer_id", length = 64)
    private String waferId;

    @Column(name = "run_no", nullable = false)
    private Integer runNo = 1;

    @Column(name = "input_value")
    private Double inputValue;

    @Column(name = "predicted_output")
    private Double predictedOutput;

    @Column(name = "recipe_setting")
    private Double recipeSetting;

    @Column(name = "measured_output")
    private Double measuredOutput;

    @Column
    private Double error;

    @Column
    private Double correction;

    @Column(name = "run_at")
    private Instant runAt;
}
