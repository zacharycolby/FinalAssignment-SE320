package com.digitaltherapy.repository;

import com.digitaltherapy.entity.SafetyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SafetyPlanRepository extends JpaRepository<SafetyPlan, Long> {
    Optional<SafetyPlan> findByUserId(Long userId);
}
