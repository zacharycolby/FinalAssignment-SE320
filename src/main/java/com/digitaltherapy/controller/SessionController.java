package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.ChatMessage;
import com.digitaltherapy.service.TherapySessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Therapy Sessions", description = "CBT session management and AI chat")
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    private final TherapySessionService sessionService;
    private final CurrentUserHelper currentUser;

    @GetMapping("/modules")
    @Operation(summary = "Get all available CBT session modules")
    public ResponseEntity<List<SessionModuleDto>> getModules() {
        return ResponseEntity.ok(sessionService.getAllModules());
    }

    @PostMapping("/start")
    @Operation(summary = "Start a new therapy session")
    public ResponseEntity<ActiveSessionDto> startSession(
        @RequestParam(required = false) Long moduleId) {
        return ResponseEntity.ok(sessionService.startSession(currentUser.getCurrentUserId(), moduleId));
    }

    @PostMapping("/{sessionId}/chat")
    @Operation(summary = "Send a message in an active session")
    public ResponseEntity<ChatResponse> chat(
        @PathVariable Long sessionId,
        @RequestBody ChatRequest request) {
        return ResponseEntity.ok(sessionService.chat(currentUser.getCurrentUserId(), sessionId, request.getMessage()));
    }

    @PostMapping("/{sessionId}/end")
    @Operation(summary = "End a session and generate summary")
    public ResponseEntity<SessionSummaryDto> endSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(sessionService.endSession(currentUser.getCurrentUserId(), sessionId));
    }

    @GetMapping("/{sessionId}/history")
    @Operation(summary = "Get chat history for a session")
    public ResponseEntity<List<ChatMessage>> getHistory(@PathVariable Long sessionId) {
        return ResponseEntity.ok(sessionService.getSessionHistory(currentUser.getCurrentUserId(), sessionId));
    }

    @GetMapping
    @Operation(summary = "Get all sessions for the current user")
    public ResponseEntity<List<SessionHistoryEntry>> getMySessions() {
        return ResponseEntity.ok(sessionService.getUserSessionHistory(currentUser.getCurrentUserId()));
    }
}
