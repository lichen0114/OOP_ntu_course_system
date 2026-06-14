package com.ntu.planner.repository;

import com.ntu.planner.entity.Preference;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenceRepository extends JpaRepository<Preference, Long> {
    Optional<Preference> findByStudent_Id(Long studentId);
}
