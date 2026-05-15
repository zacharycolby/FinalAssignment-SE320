package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TherapySessionServiceExtendedTest {

    @Mock TherapySessionRepository sessionRepository;
    @Mock ChatMessageRepository chatMessageRepository;
    @Mock SessionModuleRepository moduleRepository;
    @Mock UserRepository userRepository;
    @Mock AiService aiService;

    @InjectMocks TherapySessionService sessionService;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = User.builder().id(1L).username("testuser").email("t@t.com").build();
    }

    @Test
    void startSession_closesExistingActiveSession() {
        TherapySession active = TherapySession.builder()
            .id(99L).user(testUser).status(TherapySession.SessionStatus.ACTIVE).build();
        TherapySession newSession = TherapySession.builder()
            .id(1L).user(testUser).status(TherapySession.SessionStatus.ACTIVE)
            .startedAt(LocalDateTime.now()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(sessionRepository.findByUserIdAndStatus(1L, TherapySession.SessionStatus.ACTIVE))
            .thenReturn(Optional.of(active));
        when(sessionRepository.save(any())).thenReturn(newSession);
        when(aiService.chat(any(), any())).thenReturn("Welcome!");
        when(chatMessageRepository.save(any())).thenReturn(new ChatMessage());

        ActiveSessionDto result = sessionService.startSession(1L, null);

        assertThat(result.getSessionId()).isEqualTo(1L);
        verify(sessionRepository, times(2)).save(any());
    }

    @Test
    void startSession_withModule_setsModule() {
        SessionModule module = SessionModule.builder()
            .id(1L).title("CBT Intro").category("FOUNDATION").durationMinutes(30).build();
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).module(module)
            .status(TherapySession.SessionStatus.ACTIVE)
            .startedAt(LocalDateTime.now()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(sessionRepository.findByUserIdAndStatus(1L, TherapySession.SessionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(sessionRepository.save(any())).thenReturn(session);
        when(aiService.chat(any(), any())).thenReturn("Welcome to CBT Intro!");
        when(chatMessageRepository.save(any())).thenReturn(new ChatMessage());

        ActiveSessionDto result = sessionService.startSession(1L, 1L);

        assertThat(result.getModule()).isNotNull();
        assertThat(result.getModule().getTitle()).isEqualTo("CBT Intro");
    }

    @Test
    void endSession_notFound_throws() {
        when(sessionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> sessionService.endSession(1L, 99L))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void endSession_completesSession() {
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).status(TherapySession.SessionStatus.ACTIVE).build();
        ChatMessage msg1 = ChatMessage.builder()
            .role(ChatMessage.MessageRole.USER).content("Hello").build();
        ChatMessage msg2 = ChatMessage.builder()
            .role(ChatMessage.MessageRole.ASSISTANT).content("Hi there").build();

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(1L))
            .thenReturn(List.of(msg1, msg2));
        when(aiService.generateSessionSummary(any())).thenReturn("Good session");
        when(sessionRepository.save(any())).thenReturn(session);

        SessionSummaryDto result = sessionService.endSession(1L, 1L);

        assertThat(result.getSummary()).isEqualTo("Good session");
        assertThat(result.getMessageCount()).isEqualTo(2);
    }

    @Test
    void chat_success_savesMessages() {
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).status(TherapySession.SessionStatus.ACTIVE).build();
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(1L)).thenReturn(List.of());
        when(aiService.chat(any(), any())).thenReturn("AI response here");
        when(chatMessageRepository.save(any())).thenReturn(new ChatMessage());

        ChatResponse result = sessionService.chat(1L, 1L, "Hello");

        assertThat(result.getResponse()).isEqualTo("AI response here");
        verify(chatMessageRepository, times(2)).save(any());
    }

    @Test
    void getSessionHistory_unauthorized_throws() {
        User other = User.builder().id(2L).build();
        TherapySession session = TherapySession.builder().id(1L).user(other).build();
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.getSessionHistory(1L, 1L))
            .isInstanceOf(RuntimeException.class).hasMessageContaining("Unauthorized");
    }

    @Test
    void getUserSessionHistory_mapsSessions() {
        SessionModule module = SessionModule.builder().id(1L).title("CBT").build();
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).module(module)
            .status(TherapySession.SessionStatus.COMPLETED)
            .startedAt(LocalDateTime.now()).summary("Good").build();
        when(sessionRepository.findByUserIdOrderByStartedAtDesc(1L)).thenReturn(List.of(session));

        List<SessionHistoryEntry> result = sessionService.getUserSessionHistory(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getModuleTitle()).isEqualTo("CBT");
        assertThat(result.get(0).getStatus()).isEqualTo("COMPLETED");
    }

    @Test
    void getUserSessionHistory_noModule_usesOpenSession() {
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).module(null)
            .status(TherapySession.SessionStatus.ACTIVE)
            .startedAt(LocalDateTime.now()).build();
        when(sessionRepository.findByUserIdOrderByStartedAtDesc(1L)).thenReturn(List.of(session));

        List<SessionHistoryEntry> result = sessionService.getUserSessionHistory(1L);

        assertThat(result.get(0).getModuleTitle()).isEqualTo("Open Session");
    }
}
