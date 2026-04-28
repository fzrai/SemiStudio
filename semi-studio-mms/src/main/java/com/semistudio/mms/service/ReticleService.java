package com.semistudio.mms.service;

import com.semistudio.common.PageResult;
import com.semistudio.common.exception.BusinessException;
import com.semistudio.common.exception.ErrorCode;
import com.semistudio.mms.dto.ReticleQuery;
import com.semistudio.mms.dto.ReticleVO;
import com.semistudio.mms.entity.Reticle;
import com.semistudio.mms.entity.ReticleStatus;
import com.semistudio.mms.repository.ReticleRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ReticleService {

    private final ReticleRepository reticleRepository;

    public ReticleVO createReticle(Reticle request) {
        if (reticleRepository.existsByReticleId(request.getReticleId())) {
            throw new BusinessException(ErrorCode.LOT_NOT_FOUND.getCode(),
                    "Reticle ID already exists: " + request.getReticleId());
        }

        Reticle reticle = new Reticle();
        reticle.setReticleId(request.getReticleId());
        reticle.setReticleName(request.getReticleName());
        reticle.setPatternSet(request.getPatternSet());
        reticle.setUsageLimit(request.getUsageLimit());
        reticle.setCleanliness(request.getCleanliness());
        reticle.setLocation(request.getLocation());
        reticle.setStatus(ReticleStatus.IDLE);

        if (isToolLocation(request.getLocation())) {
            reticle.setStatus(ReticleStatus.IN_USE);
        }

        reticle = reticleRepository.save(reticle);
        log.info("Reticle created: {}", reticle.getReticleId());
        return toVO(reticle);
    }

    @Transactional(readOnly = true)
    public ReticleVO getReticle(Long id) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));
        return toVO(reticle);
    }

    @Transactional(readOnly = true)
    public ReticleVO getReticleByReticleId(String reticleId) {
        Reticle reticle = reticleRepository.findByReticleId(reticleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));
        return toVO(reticle);
    }

    @Transactional(readOnly = true)
    public PageResult<ReticleVO> queryReticles(ReticleQuery query) {
        Specification<Reticle> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }
            if (query.getLocation() != null && !query.getLocation().isBlank()) {
                predicates.add(cb.equal(root.get("location"), query.getLocation()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(query.getPage(), query.getSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Reticle> page = reticleRepository.findAll(spec, pageable);

        List<ReticleVO> records = page.getContent().stream()
                .map(this::toVO)
                .toList();

        return PageResult.of(page.getNumber(), page.getSize(), page.getTotalElements(), records);
    }

    public ReticleVO updateReticle(Long id, Reticle update) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));

        if (update.getReticleName() != null) {
            reticle.setReticleName(update.getReticleName());
        }
        if (update.getPatternSet() != null) {
            reticle.setPatternSet(update.getPatternSet());
        }
        if (update.getUsageLimit() > 0) {
            reticle.setUsageLimit(update.getUsageLimit());
        }
        if (update.getLocation() != null) {
            reticle.setLocation(update.getLocation());
            if (isToolLocation(update.getLocation())) {
                reticle.setStatus(ReticleStatus.IN_USE);
            }
        }

        reticle = reticleRepository.save(reticle);
        return toVO(reticle);
    }

    public ReticleVO useReticle(Long id) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));

        reticle.setUsageCount(reticle.getUsageCount() + 1);
        reticle.setStatus(ReticleStatus.IN_USE);

        // Check usage limit
        if (reticle.getUsageLimit() > 0 && reticle.getUsageCount() >= reticle.getUsageLimit()) {
            log.warn("Reticle {} has reached usage limit: {}/{}",
                    reticle.getReticleId(), reticle.getUsageCount(), reticle.getUsageLimit());
        }

        reticle = reticleRepository.save(reticle);
        log.info("Reticle {} used: count={}", reticle.getReticleId(), reticle.getUsageCount());
        return toVO(reticle);
    }

    public ReticleVO cleanReticle(Long id) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));

        reticle.setCleanliness(100);
        reticle.setLastCleanedAt(Instant.now());
        reticle.setStatus(ReticleStatus.IDLE);

        reticle = reticleRepository.save(reticle);
        log.info("Reticle {} cleaned", reticle.getReticleId());
        return toVO(reticle);
    }

    public ReticleVO updateCleanliness(Long id, int cleanliness) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));

        reticle.setCleanliness(cleanliness);
        reticle = reticleRepository.save(reticle);
        return toVO(reticle);
    }

    public ReticleVO updateLocation(Long id, String location) {
        Reticle reticle = reticleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RETICLE_NOT_FOUND));

        reticle.setLocation(location);
        if (isToolLocation(location)) {
            reticle.setStatus(ReticleStatus.IN_USE);
        } else {
            reticle.setStatus(ReticleStatus.IDLE);
        }

        reticle = reticleRepository.save(reticle);
        log.info("Reticle {} moved to {}", reticle.getReticleId(), location);
        return toVO(reticle);
    }

    /**
     * Determines if a location string represents a tool (equipment) location.
     * Tool locations typically follow naming patterns like "EQP_", "TOOL_", etc.
     */
    private boolean isToolLocation(String location) {
        if (location == null || location.isBlank()) {
            return false;
        }
        String upper = location.toUpperCase();
        return upper.startsWith("EQP_") || upper.startsWith("TOOL_") || upper.startsWith("MACHINE_");
    }

    private ReticleVO toVO(Reticle r) {
        ReticleVO vo = new ReticleVO();
        vo.setId(r.getId());
        vo.setReticleId(r.getReticleId());
        vo.setReticleName(r.getReticleName());
        vo.setPatternSet(r.getPatternSet());
        vo.setUsageCount(r.getUsageCount());
        vo.setUsageLimit(r.getUsageLimit());
        vo.setCleanliness(r.getCleanliness());
        vo.setLastCleanedAt(r.getLastCleanedAt());
        vo.setLocation(r.getLocation());
        vo.setStatus(r.getStatus());
        vo.setCreatedAt(r.getCreatedAt());
        vo.setUpdatedAt(r.getUpdatedAt());
        return vo;
    }
}
