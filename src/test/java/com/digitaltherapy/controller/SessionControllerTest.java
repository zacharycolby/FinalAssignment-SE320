package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.ChatMessage;
import com.digitaltherapy.service.TherapySessionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionControllerTest {

    @Mock TherapySessionService sessionService;
    @Mock CurrentUserHelper currentUser;
    @InjectMocks SessionController controller;

    @Test
    void getModules_returnsList() {
        SessionModuleDto module = SessionModuleDto.builder().id(1L).title("CBT Basics").build();
        when(sessionService.getAllModules()).thenReturn(List.of(module));

        ResponseEntity<List<SessionModuleDto>> response = controller.getModules();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getTitle()).isEqualTo("CBT Basics");
    }

    @Test
    void startSession_withModuleId_returnsActiveSession() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        ActiveSessionDto dto = ActiveSessionDto.builder().sessionId(10L).build();
        when(sessionService.startSession(1L, 2L)).thenReturn(dto);

        ResponseEntity<ActiveSessionDto> response = controller.startSession(2L);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getSessionId()).isEqualTo(10L);
    }

    @Test
    void startSession_withoutModuleId_returnsActiveSession() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        ActiveSessionDto dto = ActiveSessionDto.builder().sessionId(11L).build();
        when(sessionService.startSession(1L, null)).thenReturn(dto);

        ResponseEntity<ActiveSessionDto> response = controller.startSession(null);

        assertThat(response.getBody().getSessionId()).isEqualTo(11L);
    }

    @Test
    void chat_returnsAiResponse() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        ChatRequest request = ChatRequest.builder().message("I feel anxious").build();
        ChatResponse chatResponse = ChatResponse.builder().response("Let's explore that.").build();
        when(sessionService.chat(1L, 5L, "I feel anxious")).thenReturn(chatResponse);

        ResponseEntity<ChatResponse> response = controller.chat(5L, request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getResponse()).isEqualTo("Let's explore that.");
    }

    @Test
    void endSession_returnsSummary() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        SessionSummaryDto summary = SessionSummaryDto.builder().sessionId(5L).messageCount(4).build();
        when(sessionService.endSession(1L, 5L)).thenReturn(summary);

        ResponseEntity<SessionSummaryDto> response = controller.endSession(5L);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getMessageCount()).isEqualTo(4);
    }

    @Test
    void getHistory_returnsMessages() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        ChatMessage msg = new ChatMessage();
        when(sessionService.getSessionHistory(1L, 5L)).thenReturn(List.of(msg));

        ResponseEntity<List<ChatMessage>> response = controller.getHistory(5L);

        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void getMySessions_returnsHistory() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        SessionHistoryEntry entry = SessionHistoryEntry.builder().sessionId(5L).status("COMPLETED").build();
        when(sessionService.getUserSessionHistory(1L)).thenReturn(List.of(entry));

        ResponseEntity<List<SessionHistoryEntry>> response = controller.getMySessions();

        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getStatus()).isEqualTo("COMPLETED");
    }
}
