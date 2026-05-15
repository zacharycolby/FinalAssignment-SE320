package com.digitaltherapy.repository;

import com.digitaltherapy.entity.SessionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SessionModuleRepository extends JpaRepository<SessionModule, Long> {
    List<SessionModule> findByCategory(String category);
}
