package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
// import com.digitaltherapy.entity.SafetyPlan;
// import com.digitaltherapy.entity.User;
// import com.digitaltherapy.entity.TherapySession;
import com.digitaltherapy.repository.*;
// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
// import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProgressService {

    private final TherapySessionRepository sessionRepository;
    private final DiaryEntryRepository diaryEntryRepository;
    private final AiService aiService;

    public WeeklyProgressDto getWeeklyProgress(Long userId) {
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7);
        LocalDateTime now = LocalDateTime.now();

        long sessions = sessionRepository.countByUserIdAndStartedAtBetween(userId, weekStart, now);
        long diaryEntries = diaryEntryRepository.countByUserIdAndCreatedAtBetween(userId, weekStart, now);

        return WeeklyProgressDto.builder()
            .sessionsCompleted((int) sessions)
            .diaryEntriesCount((int) diaryEntries)
            .averageMoodScore(6.5)
            .topDistortions(List.of("Catastrophizing", "All-or-Nothing Thinking"))
            .weekStartDate(weekStart.format(DateTimeFormatter.ISO_DATE))
            .weekEndDate(now.format(DateTimeFormatter.ISO_DATE))
            .build();
    }

    public String getWeeklyInsights(Long userId) {
        WeeklyProgressDto progress = getWeeklyProgress(userId);
        String summary = String.format("Sessions: %d, Diary entries: %d",
            progress.getSessionsCompleted(), progress.getDiaryEntriesCount());
        return aiService.generateWeeklyInsights(summary);
    }
}
