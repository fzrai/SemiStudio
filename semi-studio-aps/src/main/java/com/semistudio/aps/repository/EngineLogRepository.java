package com.semistudio.aps.repository;

import com.semistudio.aps.entity.EngineLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EngineLogRepository extends JpaRepository<EngineLog, Long> {

    List<EngineLog> findByTaskIdOrderByIterationAsc(Long taskId);

    void deleteByTaskId(Long taskId);
}
