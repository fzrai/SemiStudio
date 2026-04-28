package com.semistudio.fdc.controller;

import com.semistudio.common.PageResult;
import com.semistudio.common.Result;
import com.semistudio.fdc.dto.*;
import com.semistudio.fdc.entity.FdcAnomaly;
import com.semistudio.fdc.service.AnomalyService;
import com.semistudio.fdc.service.MlModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/fdc/ml")
@RequiredArgsConstructor
public class MLController {

    private final AnomalyService anomalyService;
    private final MlModelService mlModelService;

    // ============ Anomaly ============

    /**
     * Record an anomaly detection event.
     */
    @PostMapping("/anomaly")
    public Result<AnomalyVO> recordAnomaly(@RequestBody FdcAnomaly anomaly) {
        AnomalyVO result = anomalyService.recordAnomaly(anomaly);
        return Result.ok(result);
    }

    /**
     * Query anomalies with pagination.
     */
    @PostMapping("/anomaly/query")
    public Result<PageResult<AnomalyVO>> queryAnomalies(@RequestBody AnomalyQuery query) {
        PageResult<AnomalyVO> result = anomalyService.queryAnomalies(query);
        return Result.ok(result);
    }

    /**
     * Get a single anomaly by ID.
     */
    @GetMapping("/anomaly/{id}")
    public Result<AnomalyVO> getAnomaly(@PathVariable Long id) {
        AnomalyVO result = anomalyService.getAnomaly(id);
        return Result.ok(result);
    }

    /**
     * Acknowledge an anomaly.
     */
    @PostMapping("/anomaly/{id}/acknowledge")
    public Result<AnomalyVO> acknowledgeAnomaly(
            @PathVariable Long id,
            @RequestParam String acknowledgedBy) {
        AnomalyVO result = anomalyService.acknowledgeAnomaly(id, acknowledgedBy);
        return Result.ok(result);
    }

    /**
     * Get all unacknowledged anomalies.
     */
    @GetMapping("/anomaly/unacknowledged")
    public Result<List<AnomalyVO>> getUnacknowledged() {
        List<AnomalyVO> result = anomalyService.getUnacknowledged();
        return Result.ok(result);
    }

    // ============ Prediction ============

    /**
     * Submit prediction request (records resulting anomaly if score exceeds threshold).
     */
    @PostMapping("/prediction")
    public Result<AnomalyVO> predict(@RequestBody FdcAnomaly detection) {
        AnomalyVO result = anomalyService.recordAnomaly(detection);
        return Result.ok(result);
    }

    // ============ Model Management ============

    /**
     * Register a new ML model.
     */
    @PostMapping("/models")
    public Result<VMModelVO> registerModel(@RequestBody MlModelCreateRequest request) {
        VMModelVO result = mlModelService.registerModel(request);
        return Result.ok(result);
    }

    /**
     * List ML models, optionally filtered.
     */
    @GetMapping("/models")
    public Result<List<VMModelVO>> listModels(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String targetDevice,
            @RequestParam(required = false) String targetParam) {
        List<VMModelVO> result = mlModelService.listModels(status, targetDevice, targetParam);
        return Result.ok(result);
    }

    /**
     * Get a specific ML model by ID.
     */
    @GetMapping("/models/{id}")
    public Result<VMModelVO> getModel(@PathVariable Long id) {
        VMModelVO result = mlModelService.getModel(id);
        return Result.ok(result);
    }

    /**
     * Update a model's metadata after training.
     */
    @PutMapping("/models/{id}/meta")
    public Result<VMModelVO> updateModelMeta(
            @PathVariable Long id,
            @RequestParam String modelMetaPath,
            @RequestParam(required = false) String metrics) {
        VMModelVO result = mlModelService.updateModelMeta(id, modelMetaPath, metrics != null ? metrics : "{}");
        return Result.ok(result);
    }

    /**
     * Deploy a model to production.
     */
    @PostMapping("/models/{id}/deploy")
    public Result<VMModelVO> deployModel(@PathVariable Long id) {
        VMModelVO result = mlModelService.deployModel(id);
        return Result.ok(result);
    }

    /**
     * Retire a model.
     */
    @PostMapping("/models/{id}/retire")
    public Result<VMModelVO> retireModel(@PathVariable Long id) {
        VMModelVO result = mlModelService.retireModel(id);
        return Result.ok(result);
    }

    /**
     * Delete a model from the registry.
     */
    @DeleteMapping("/models/{id}")
    public Result<Void> deleteModel(@PathVariable Long id) {
        mlModelService.deleteModel(id);
        return Result.ok();
    }
}
