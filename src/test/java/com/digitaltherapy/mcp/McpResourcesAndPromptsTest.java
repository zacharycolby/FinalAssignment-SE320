package com.digitaltherapy.mcp;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.*;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class McpResourcesAndPromptsTest {

    @Mock DiaryService diaryService;
    @Mock TherapySessionService sessionService;
    @Mock ProgressService progressService;
    @Mock CrisisService crisisService;
    @InjectMocks McpResourcesAndPrompts mcp;

    // SyncResourceSpecification and SyncPromptSpecification are records;
    // their accessor names are readHandler() and promptHandler() respectively.
    // We pass null for exchange — our handlers don't use it.
    private final McpSyncServerExchange exchange = null;

    @Test
    void therapyResources_returnsTenResources() {
        assertThat(mcp.therapyResources()).hasSize(10);
    }

    @Test
    void therapyPrompts_returnsThreePrompts() {
        assertThat(mcp.therapyPrompts()).hasSize(3);
    }

    @Test
    void diaryResource_callsDiaryService() {
        when(diaryService.getUserEntries(42L)).thenReturn(List.of());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(0);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://diary/42"));
        verify(diaryService).getUserEntries(42L);
    }

    @Test
    void diaryResource_invalidId_returnsErrorText() {
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(0);
        McpSchema.ReadResourceResult result = spec.readHandler().apply(
            exchange, new McpSchema.ReadResourceRequest("therapy://diary/notanumber"));
        String text = ((McpSchema.TextResourceContents) result.contents().get(0)).text();
        assertThat(text).contains("Error");
    }

    @Test
    void sessionsResource_callsSessionService() {
        when(sessionService.getUserSessionHistory(1L)).thenReturn(List.of());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(1);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://sessions/1"));
        verify(sessionService).getUserSessionHistory(1L);
    }

    @Test
    void progressResource_callsProgressService() {
        when(progressService.getWeeklyProgress(1L))
            .thenReturn(WeeklyProgressDto.builder().sessionsCompleted(2).build());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(2);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://progress/1"));
        verify(progressService).getWeeklyProgress(1L);
    }

    @Test
    void safetyPlanResource_callsCrisisService() {
        when(crisisService.getSafetyPlan(1L)).thenReturn(SafetyPlanDto.builder().build());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(3);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://safety-plan/1"));
        verify(crisisService).getSafetyPlan(1L);
    }

    @Test
    void copingStrategiesResource_callsCrisisService() {
        when(crisisService.getCopingStrategies()).thenReturn(List.of());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(4);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://coping-strategies"));
        verify(crisisService).getCopingStrategies();
    }

    @Test
    void crisisResourcesResource_returnsHardcodedContent() {
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(5);
        McpSchema.ReadResourceResult result = spec.readHandler().apply(
            exchange, new McpSchema.ReadResourceRequest("therapy://crisis/resources"));
        String text = ((McpSchema.TextResourceContents) result.contents().get(0)).text();
        assertThat(text).contains("988");
    }

    @Test
    void modulesResource_callsSessionService() {
        when(sessionService.getAllModules()).thenReturn(List.of());
        McpServerFeatures.SyncResourceSpecification spec = mcp.therapyResources().get(6);
        spec.readHandler().apply(exchange, new McpSchema.ReadResourceRequest("therapy://modules"));
        verify(sessionService).getAllModules();
    }

    @Test
    void thoughtAnalysisPrompt_containsInputInContent() {
        McpServerFeatures.SyncPromptSpecification spec = mcp.therapyPrompts().get(0);
        McpSchema.GetPromptResult result = spec.promptHandler().apply(exchange,
            new McpSchema.GetPromptRequest("thought_analysis",
                Map.of("situation", "Lost my job",
                       "automaticThought", "I'm worthless",
                       "emotions", "sad")));
        String content = ((McpSchema.TextContent) result.messages().get(0).content()).text();
        assertThat(content).contains("Lost my job").contains("I'm worthless").contains("sad");
    }

    @Test
    void sessionSummaryPrompt_containsSessionId() {
        McpServerFeatures.SyncPromptSpecification spec = mcp.therapyPrompts().get(1);
        McpSchema.GetPromptResult result = spec.promptHandler().apply(exchange,
            new McpSchema.GetPromptRequest("session_summary",
                Map.of("sessionId", "10", "transcript", "User: anxious")));
        String content = ((McpSchema.TextContent) result.messages().get(0).content()).text();
        assertThat(content).contains("10");
    }

    @Test
    void weeklyCheckInPrompt_containsSessionAndDiaryCount() {
        McpServerFeatures.SyncPromptSpecification spec = mcp.therapyPrompts().get(2);
        McpSchema.GetPromptResult result = spec.promptHandler().apply(exchange,
            new McpSchema.GetPromptRequest("weekly_check_in",
                Map.of("userId", "1", "sessionsCompleted", "3", "diaryEntries", "7")));
        String content = ((McpSchema.TextContent) result.messages().get(0).content()).text();
        assertThat(content).contains("3").contains("7");
    }
}
