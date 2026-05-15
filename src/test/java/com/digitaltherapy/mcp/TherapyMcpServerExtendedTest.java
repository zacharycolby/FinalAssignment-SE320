package com.digitaltherapy.mcp;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.service.*;
import com.digitaltherapy.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TherapyMcpServerExtendedTest {

    @Mock TherapySessionService sessionService;
    @Mock DiaryService diaryService;
    @Mock CrisisService crisisService;
    @Mock ProgressService progressService;
    @Mock UserRepository userRepository;

    @InjectMocks TherapyMcpServer mcpServer;

    @Test
    void startSession_success_returnsSessionInfo() {
        ActiveSessionDto dto = ActiveSessionDto.builder()
            .sessionId(1L).userId(1L).status("ACTIVE")
            .startedAt(LocalDateTime.now()).build();
        when(sessionService.startSession(1L, null)).thenReturn(dto);

        String result = mcpServer.startSession(1L, null);

        assertThat(result).contains("Session started").contains("ID=1");
    }

    @Test
    void startSession_withModule_includesModuleName() {
        SessionModuleDto module = SessionModuleDto.builder().id(1L).title("CBT Intro").build();
        ActiveSessionDto dto = ActiveSessionDto.builder()
            .sessionId(2L).userId(1L).module(module).status("ACTIVE")
            .startedAt(LocalDateTime.now()).build();
        when(sessionService.startSession(1L, 1L)).thenReturn(dto);

        String result = mcpServer.startSession(1L, 1L);

        assertThat(result).contains("CBT Intro");
    }

    @Test
    void startSession_onError_returnsErrorMessage() {
        when(sessionService.startSession(any(), any())).thenThrow(new RuntimeException("DB error"));
        String result = mcpServer.startSession(1L, null);
        assertThat(result).contains("Error starting session");
    }

    @Test
    void chatInSession_success_returnsResponse() {
        ChatResponse chatResp = ChatResponse.builder()
            .response("How are you feeling?").timestamp(LocalDateTime.now()).build();
        when(sessionService.chat(1L, 1L, "Hello")).thenReturn(chatResp);

        String result = mcpServer.chatInSession(1L, 1L, "Hello");

        assertThat(result).isEqualTo("How are you feeling?");
    }

    @Test
    void chatInSession_onError_returnsErrorMessage() {
        when(sessionService.chat(any(), any(), any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.chatInSession(1L, 1L, "Hi");
        assertThat(result).contains("Error in chat");
    }

    @Test
    void endSession_success_returnsSummary() {
        SessionSummaryDto summary = SessionSummaryDto.builder()
            .sessionId(1L).summary("Good session").messageCount(10).build();
        when(sessionService.endSession(1L, 1L)).thenReturn(summary);

        String result = mcpServer.endSession(1L, 1L);

        assertThat(result).contains("Session ended").contains("Messages=10");
    }

    @Test
    void endSession_onError_returnsErrorMessage() {
        when(sessionService.endSession(any(), any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.endSession(1L, 1L);
        assertThat(result).contains("Error ending session");
    }

    @Test
    void getSessionHistory_returnsMessages() {
        ChatMessage msg = ChatMessage.builder()
            .role(ChatMessage.MessageRole.USER).content("Hello").build();
        when(sessionService.getSessionHistory(1L, 1L)).thenReturn(List.of(msg));

        String result = mcpServer.getSessionHistory(1L, 1L);

        assertThat(result).contains("Hello");
    }

    @Test
    void getSessionHistory_onError_returnsError() {
        when(sessionService.getSessionHistory(any(), any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.getSessionHistory(1L, 1L);
        assertThat(result).contains("Error fetching history");
    }

    @Test
    void listSessions_withSessions_returnsList() {
        SessionHistoryEntry entry = SessionHistoryEntry.builder()
            .sessionId(1L).moduleTitle("CBT Intro").status("COMPLETED")
            .startedAt(LocalDateTime.now()).build();
        when(sessionService.getUserSessionHistory(1L)).thenReturn(List.of(entry));

        String result = mcpServer.listSessions(1L);

        assertThat(result).contains("ID=1").contains("CBT Intro");
    }

    @Test
    void listSessions_empty_returnsNoSessionsMessage() {
        when(sessionService.getUserSessionHistory(1L)).thenReturn(List.of());
        String result = mcpServer.listSessions(1L);
        assertThat(result).contains("No sessions found");
    }

    @Test
    void createDiaryEntry_success_returnsEntryInfo() {
        DiaryEntryResponse entry = DiaryEntryResponse.builder()
            .id(1L).aiAnalysis("You are catastrophizing")
            .reframingPrompts("Is it really that bad?").build();
        when(diaryService.createEntry(eq(1L), any())).thenReturn(entry);

        String result = mcpServer.createDiaryEntry(1L, "Work", "I will fail", "anxious");

        assertThat(result).contains("Diary entry created").contains("ID=1");
    }

    @Test
    void createDiaryEntry_onError_returnsError() {
        when(diaryService.createEntry(any(), any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.createDiaryEntry(1L, "s", "t", "e");
        assertThat(result).contains("Error creating diary entry");
    }

    @Test
    void deleteDiaryEntry_success_returnsConfirmation() {
        doNothing().when(diaryService).deleteEntry(1L, 1L);
        String result = mcpServer.deleteDiaryEntry(1L, 1L);
        assertThat(result).contains("deleted successfully");
    }

    @Test
    void deleteDiaryEntry_onError_returnsError() {
        doThrow(new RuntimeException("not found")).when(diaryService).deleteEntry(any(), any());
        String result = mcpServer.deleteDiaryEntry(1L, 99L);
        assertThat(result).contains("Error deleting entry");
    }

    @Test
    void updateSafetyPlan_success_returnsConfirmation() {
        when(crisisService.updateSafetyPlan(eq(1L), any())).thenReturn(SafetyPlanDto.builder().id(1L).build());
        String result = mcpServer.updateSafetyPlan(1L, "signs", "coping", "contacts", "prof", "env");
        assertThat(result).contains("updated successfully");
    }

    @Test
    void updateSafetyPlan_onError_returnsError() {
        when(crisisService.updateSafetyPlan(any(), any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.updateSafetyPlan(1L, "s", "c", "sc", "pc", "se");
        assertThat(result).contains("Error updating safety plan");
    }

    @Test
    void getCopingStrategies_onError_returnsError() {
        when(crisisService.getCopingStrategies()).thenThrow(new RuntimeException("error"));
        String result = mcpServer.getCopingStrategies();
        assertThat(result).contains("Error fetching coping strategies");
    }

    @Test
    void getSafetyPlan_onError_returnsError() {
        when(crisisService.getSafetyPlan(any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.getSafetyPlan(1L);
        assertThat(result).contains("Error fetching safety plan");
    }

    @Test
    void detectCrisis_onError_returnsError() {
        when(crisisService.detectCrisis(any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.detectCrisis("text");
        assertThat(result).contains("Error detecting crisis");
    }

    @Test
    void getWeeklyProgress_onError_returnsError() {
        when(progressService.getWeeklyProgress(any())).thenThrow(new RuntimeException("error"));
        String result = mcpServer.getWeeklyProgress(1L);
        assertThat(result).contains("Error fetching progress");
    }
}
