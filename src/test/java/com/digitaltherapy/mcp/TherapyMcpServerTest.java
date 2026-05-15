package com.digitaltherapy.mcp;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.*;
import com.digitaltherapy.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TherapyMcpServerTest {

    @Mock TherapySessionService sessionService;
    @Mock DiaryService diaryService;
    @Mock CrisisService crisisService;
    @Mock ProgressService progressService;
    @Mock UserRepository userRepository;

    @InjectMocks TherapyMcpServer mcpServer;

    @Test
    void getCopingStrategies_returnsList() {
        List<CopingStrategyDto> strategies = List.of(
            CopingStrategyDto.builder().id(1L).title("Deep Breathing")
                .description("Breathe deeply").category("RELAXATION").build()
        );
        when(crisisService.getCopingStrategies()).thenReturn(strategies);

        String result = mcpServer.getCopingStrategies();

        assertThat(result).contains("Deep Breathing");
        assertThat(result).contains("RELAXATION");
    }

    @Test
    void detectCrisis_lowRisk_returnsLow() {
        CrisisDetectionResult result = CrisisDetectionResult.builder()
            .riskLevel("LOW").requiresImmediate(false)
            .indicators(List.of()).recommendedAction("Continue monitoring").build();
        when(crisisService.detectCrisis(any())).thenReturn(result);

        String output = mcpServer.detectCrisis("I'm feeling a bit stressed today");

        assertThat(output).contains("LOW");
        assertThat(output).contains("false");
    }

    @Test
    void getWeeklyProgress_returnsFormattedString() {
        WeeklyProgressDto progress = WeeklyProgressDto.builder()
            .sessionsCompleted(3).diaryEntriesCount(5)
            .averageMoodScore(7.0).topDistortions(List.of("Catastrophizing"))
            .weekStartDate("2025-05-01").weekEndDate("2025-05-07").build();
        when(progressService.getWeeklyProgress(1L)).thenReturn(progress);

        String result = mcpServer.getWeeklyProgress(1L);

        assertThat(result).contains("Sessions=3");
        assertThat(result).contains("Catastrophizing");
    }

    @Test
    void getDiaryEntries_empty_returnsMessage() {
        when(diaryService.getUserEntries(1L)).thenReturn(List.of());

        String result = mcpServer.getDiaryEntries(1L);

        assertThat(result).contains("No diary entries found");
    }

    @Test
    void getSafetyPlan_noplan_returnsMessage() {
        when(crisisService.getSafetyPlan(1L)).thenReturn(SafetyPlanDto.builder().build());

        String result = mcpServer.getSafetyPlan(1L);

        assertThat(result).contains("No safety plan");
    }
}
