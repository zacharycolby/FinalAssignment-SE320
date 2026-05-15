package com.digitaltherapy.repository;

import com.digitaltherapy.entity.TherapySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TherapySessionRepository extends JpaRepository<TherapySession, Long> {
    List<TherapySession> findByUserIdOrderByStartedAtDesc(Long userId);
    Optional<TherapySession> findByUserIdAndStatus(Long userId, TherapySession.SessionStatus status);
    long countByUserIdAndStartedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
    long countByUserIdAndStatus(Long userId, TherapySession.SessionStatus status);
}
