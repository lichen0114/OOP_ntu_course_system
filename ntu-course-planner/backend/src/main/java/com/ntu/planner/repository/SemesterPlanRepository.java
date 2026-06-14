package com.ntu.planner.repository;

import com.ntu.planner.entity.SemesterPlan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterPlanRepository extends JpaRepository<SemesterPlan, Long> {
    List<SemesterPlan> findByStudentIdOrderByYearNumberAscTermAsc(Long studentId);
}
