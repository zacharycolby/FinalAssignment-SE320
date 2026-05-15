package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TherapySessionService {

    private final TherapySessionRepository sessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SessionModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final AiService aiService;

    public List<SessionModuleDto> getAllModules() {
        return moduleRepository.findAll().stream()
            .map(m -> SessionModuleDto.builder()
                .id(m.getId()).title(m.getTitle())
                .description(m.getDescription())
                .durationMinutes(m.getDurationMinutes())
                .category(m.getCategory()).build())
            .collect(Collectors.toList());
    }

    @Transactional
    public ActiveSessionDto startSession(Long userId, Long moduleId) {
        // Close any active session first
        sessionRepository.findByUserIdAndStatus(userId, TherapySession.SessionStatus.ACTIVE)
            .ifPresent(s -> {
                s.setStatus(TherapySession.SessionStatus.ABANDONED);
                s.setEndedAt(LocalDateTime.now());
                sessionRepository.save(s);
            });

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        SessionModule module = moduleId != null
            ? moduleRepository.findById(moduleId).orElse(null) : null;

        TherapySession session = TherapySession.builder()
            .user(user).module(module).build();
        session = sessionRepository.save(session);

        // Send opening AI message
        String opening = aiService.chat(
            "The user just started a new CBT session" +
            (module != null ? " on the topic: " + module.getTitle() : "") +
            ". Greet them warmly and briefly introduce what you'll work on.",
            List.of()
        );
        chatMessageRepository.save(ChatMessage.builder()
            .session(session).role(ChatMessage.MessageRole.ASSISTANT).content(opening).build());

        SessionModuleDto moduleDto = module == null ? null : SessionModuleDto.builder()
            .id(module.getId()).title(module.getTitle())
            .description(module.getDescription())
            .durationMinutes(module.getDurationMinutes())
            .category(module.getCategory()).build();

        return ActiveSessionDto.builder()
            .sessionId(session.getId()).userId(userId)
            .module(moduleDto).status("ACTIVE")
            .startedAt(session.getStartedAt()).build();
    }

    @Transactional
    public ChatResponse chat(Long userId, Long sessionId, String message) {
        TherapySession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        chatMessageRepository.save(ChatMessage.builder()
            .session(session).role(ChatMessage.MessageRole.USER).content(message).build());

        List<ChatMessage> history = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        List<String[]> historyPairs = buildHistoryPairs(history);

        String response = aiService.chat(message, historyPairs);

        chatMessageRepository.save(ChatMessage.builder()
            .session(session).role(ChatMessage.MessageRole.ASSISTANT).content(response).build());

        return ChatResponse.builder().response(response).timestamp(LocalDateTime.now()).build();
    }

    @Transactional
    public SessionSummaryDto endSession(Long userId, Long sessionId) {
        TherapySession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        String transcript = messages.stream()
            .map(m -> m.getRole() + ": " + m.getContent())
            .collect(Collectors.joining("\n"));

        String summary = aiService.generateSessionSummary(transcript);

        session.setStatus(TherapySession.SessionStatus.COMPLETED);
        session.setEndedAt(LocalDateTime.now());
        session.setSummary(summary);
        sessionRepository.save(session);

        return SessionSummaryDto.builder()
            .sessionId(sessionId).summary(summary)
            .endedAt(session.getEndedAt()).messageCount(messages.size()).build();
    }

    public List<ChatMessage> getSessionHistory(Long userId, Long sessionId) {
        TherapySession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public List<SessionHistoryEntry> getUserSessionHistory(Long userId) {
        return sessionRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
            .map(s -> SessionHistoryEntry.builder()
                .sessionId(s.getId())
                .moduleTitle(s.getModule() != null ? s.getModule().getTitle() : "Open Session")
                .status(s.getStatus().name())
                .startedAt(s.getStartedAt())
                .endedAt(s.getEndedAt())
                .summary(s.getSummary()).build())
            .collect(Collectors.toList());
    }

    private List<String[]> buildHistoryPairs(List<ChatMessage> messages) {
        List<String[]> pairs = new java.util.ArrayList<>();
        for (int i = 0; i < messages.size() - 1; i += 2) {
            if (i + 1 < messages.size()) {
                pairs.add(new String[]{messages.get(i).getContent(), messages.get(i + 1).getContent()});
            }
        }
        return pairs;
    }
}
