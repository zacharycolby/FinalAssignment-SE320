package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TherapySessionServiceTest {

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
    void getAllModules_returnsModules() {
        SessionModule module = SessionModule.builder()
            .id(1L).title("CBT Intro").description("Introduction").durationMinutes(30).category("FOUNDATION").build();
        when(moduleRepository.findAll()).thenReturn(List.of(module));

        List<SessionModuleDto> modules = sessionService.getAllModules();

        assertThat(modules).hasSize(1);
        assertThat(modules.get(0).getTitle()).isEqualTo("CBT Intro");
    }

    @Test
    void startSession_createsSession() {
        TherapySession session = TherapySession.builder()
            .id(1L).user(testUser).status(TherapySession.SessionStatus.ACTIVE).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(sessionRepository.findByUserIdAndStatus(1L, TherapySession.SessionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(sessionRepository.save(any())).thenReturn(session);
        when(aiService.chat(any(), any())).thenReturn("Welcome to your session!");
        when(chatMessageRepository.save(any())).thenReturn(new ChatMessage());

        ActiveSessionDto result = sessionService.startSession(1L, null);

        assertThat(result.getSessionId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void chat_unauthorized_throws() {
        User otherUser = User.builder().id(2L).build();
        TherapySession session = TherapySession.builder()
            .id(1L).user(otherUser).status(TherapySession.SessionStatus.ACTIVE).build();

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.chat(1L, 1L, "Hello"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Unauthorized");
    }

    @Test
    void getUserSessionHistory_empty() {
        when(sessionRepository.findByUserIdOrderByStartedAtDesc(1L)).thenReturn(List.of());
        assertThat(sessionService.getUserSessionHistory(1L)).isEmpty();
    }
}
