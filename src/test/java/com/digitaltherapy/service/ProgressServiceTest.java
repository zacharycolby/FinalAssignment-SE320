package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock TherapySessionRepository sessionRepository;
    @Mock DiaryEntryRepository diaryEntryRepository;
    @Mock AiService aiService;

    @InjectMocks ProgressService progressService;

    @Test
    void getWeeklyProgress_returnsDtoWithCounts() {
        when(sessionRepository.countByUserIdAndStartedAtBetween(eq(1L), any(), any())).thenReturn(3L);
        when(diaryEntryRepository.countByUserIdAndCreatedAtBetween(eq(1L), any(), any())).thenReturn(5L);

        WeeklyProgressDto result = progressService.getWeeklyProgress(1L);

        assertThat(result.getSessionsCompleted()).isEqualTo(3);
        assertThat(result.getDiaryEntriesCount()).isEqualTo(5);
        assertThat(result.getWeekStartDate()).isNotNull();
        assertThat(result.getWeekEndDate()).isNotNull();
    }

    @Test
    void getWeeklyProgress_zeroActivity_returnsZeros() {
        when(sessionRepository.countByUserIdAndStartedAtBetween(eq(1L), any(), any())).thenReturn(0L);
        when(diaryEntryRepository.countByUserIdAndCreatedAtBetween(eq(1L), any(), any())).thenReturn(0L);

        WeeklyProgressDto result = progressService.getWeeklyProgress(1L);

        assertThat(result.getSessionsCompleted()).isEqualTo(0);
        assertThat(result.getDiaryEntriesCount()).isEqualTo(0);
    }

    @Test
    void getWeeklyInsights_callsAiService() {
        when(sessionRepository.countByUserIdAndStartedAtBetween(eq(1L), any(), any())).thenReturn(2L);
        when(diaryEntryRepository.countByUserIdAndCreatedAtBetween(eq(1L), any(), any())).thenReturn(3L);
        when(aiService.generateWeeklyInsights(any())).thenReturn("Great week!");

        String result = progressService.getWeeklyInsights(1L);

        assertThat(result).isEqualTo("Great week!");
        verify(aiService).generateWeeklyInsights(any());
    }

    @Test
    void getWeeklyProgress_returnsTopDistortions() {
        when(sessionRepository.countByUserIdAndStartedAtBetween(eq(1L), any(), any())).thenReturn(1L);
        when(diaryEntryRepository.countByUserIdAndCreatedAtBetween(eq(1L), any(), any())).thenReturn(1L);

        WeeklyProgressDto result = progressService.getWeeklyProgress(1L);

        assertThat(result.getTopDistortions()).isNotNull();
        assertThat(result.getAverageMoodScore()).isGreaterThan(0);
    }
}
