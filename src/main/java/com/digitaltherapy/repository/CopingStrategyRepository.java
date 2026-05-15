package com.digitaltherapy.repository;

import com.digitaltherapy.entity.CopingStrategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CopingStrategyRepository extends JpaRepository<CopingStrategy, Long> {
    List<CopingStrategy> findByCategory(String category);
}
