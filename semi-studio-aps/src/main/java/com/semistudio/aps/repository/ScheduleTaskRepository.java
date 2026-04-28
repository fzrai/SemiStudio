package com.semistudio.aps.repository;

import com.semistudio.aps.entity.ScheduleTask;
import com.semistudio.aps.enums.ScheduleTaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleTaskRepository extends JpaRepository<ScheduleTask, Long> {

    List<ScheduleTask> findByStatus(ScheduleTaskStatus status);

    List<ScheduleTask> findByStatusIn(List<ScheduleTaskStatus> statuses);

    long countByStatus(ScheduleTaskStatus status);
}
