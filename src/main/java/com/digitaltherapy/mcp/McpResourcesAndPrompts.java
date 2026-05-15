package com.digitaltherapy.mcp;

import com.digitaltherapy.service.*;
import com.digitaltherapy.dto.TherapyDtos.*;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.util.List;
import java.util.Map;

/**
 * MCP Resources (7) and MCP Prompts (3) — Spring AI 1.0.0 GA API.
 *
 * GA renamed:
 *   SyncResourceRegistration -> SyncResourceSpecification
 *   SyncPromptRegistration   -> SyncPromptSpecification
 *
 * GA registration pattern: return List<SyncResourceSpecification> / List<SyncPromptSpecification>
 * from a single @Bean each, rather than one @Bean per item.
 *
 * Handler signature also changed: handler now receives (McpSyncServerExchange, request)
 * instead of just (request).
 */
@Configuration
@RequiredArgsConstructor
public class McpResourcesAndPrompts {

    private final @Lazy DiaryService diaryService;
    private final @Lazy TherapySessionService sessionService;
    private final @Lazy ProgressService progressService;
    private final @Lazy CrisisService crisisService;

    private McpSchema.ReadResourceResult textResult(String uri, String text) {
        return new McpSchema.ReadResourceResult(
            List.of(new McpSchema.TextResourceContents(uri, "application/json", text)));
    }

    // ─── Resources ───────────────────────────────────────────────────────────

    @Bean
    public List<McpServerFeatures.SyncResourceSpecification> therapyResources() {
        return List.of(
            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://diary/{userId}",
                    "User Thought Diary", "Diary entries for a user", "application/json", null),
                (exchange, req) -> {
                    try {
                        Long uid = Long.parseLong(req.uri().replace("therapy://diary/", ""));
                        return textResult(req.uri(), diaryService.getUserEntries(uid).toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://sessions/{userId}",
                    "User Sessions", "All sessions for a user", "application/json", null),
                (exchange, req) -> {
                    try {
                        Long uid = Long.parseLong(req.uri().replace("therapy://sessions/", ""));
                        return textResult(req.uri(), sessionService.getUserSessionHistory(uid).toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://progress/{userId}",
                    "Weekly Progress", "Weekly metrics for a user", "application/json", null),
                (exchange, req) -> {
                    try {
                        Long uid = Long.parseLong(req.uri().replace("therapy://progress/", ""));
                        return textResult(req.uri(), progressService.getWeeklyProgress(uid).toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://safety-plan/{userId}",
                    "Safety Plan", "User's personalized safety plan", "application/json", null),
                (exchange, req) -> {
                    try {
                        Long uid = Long.parseLong(req.uri().replace("therapy://safety-plan/", ""));
                        return textResult(req.uri(), crisisService.getSafetyPlan(uid).toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://coping-strategies",
                    "Coping Strategies", "All coping strategies", "application/json", null),
                (exchange, req) -> {
                    try {
                        return textResult(req.uri(), crisisService.getCopingStrategies().toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://crisis/resources",
                    "Crisis Resources", "Emergency hotlines", "application/json", null),
                (exchange, req) ->
                    textResult(req.uri(),
                        "[{\"name\":\"988 Suicide & Crisis Lifeline\",\"contact\":\"988\"}," +
                        "{\"name\":\"Crisis Text Line\",\"contact\":\"Text HOME to 741741\"}," +
                        "{\"name\":\"Emergency Services\",\"contact\":\"911\"}]")),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://modules",
                    "CBT Modules", "All available CBT modules", "application/json", null),
                (exchange, req) -> {
                    try {
                        return textResult(req.uri(), sessionService.getAllModules().toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            // ── New resources ──────────────────────────────────────────────────────

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://diary/entry/{entryId}",
                    "Single Diary Entry", "A specific diary entry by ID", "application/json", null),
                (exchange, req) -> {
                    try {
                        String raw = req.uri().replace("therapy://diary/entry/", "");
                        Long entryId = Long.parseLong(raw);
                        // getEntry requires userId; use 0L — service will throw if not found
                        DiaryEntryResponse entry = diaryService.getEntry(0L, entryId);
                        return textResult(req.uri(), entry.toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://sessions/detail/{sessionId}",
                    "Session Detail", "Full transcript for a single session", "application/json", null),
                (exchange, req) -> {
                    try {
                        String raw = req.uri().replace("therapy://sessions/detail/", "");
                        Long sessionId = Long.parseLong(raw);
                        return textResult(req.uri(),
                            sessionService.getSessionHistory(0L, sessionId).toString());
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                }),

            new McpServerFeatures.SyncResourceSpecification(
                new McpSchema.Resource("therapy://distortions",
                    "Cognitive Distortions", "All cognitive distortion definitions", "application/json", null),
                (exchange, req) -> {
                    try {
                        return textResult(req.uri(),
                            "[{\"name\":\"All-or-Nothing Thinking\",\"description\":\"Seeing things in black and white, with no middle ground\"}," +
                            "{\"name\":\"Catastrophizing\",\"description\":\"Expecting the worst possible outcome\"}," +
                            "{\"name\":\"Mind Reading\",\"description\":\"Assuming you know what others are thinking\"}," +
                            "{\"name\":\"Overgeneralization\",\"description\":\"Drawing broad conclusions from a single event\"}," +
                            "{\"name\":\"Emotional Reasoning\",\"description\":\"Assuming feelings reflect reality\"}," +
                            "{\"name\":\"Should Statements\",\"description\":\"Rigid rules about how you or others must behave\"}," +
                            "{\"name\":\"Personalization\",\"description\":\"Blaming yourself for things outside your control\"}," +
                            "{\"name\":\"Mental Filter\",\"description\":\"Focusing exclusively on negatives while ignoring positives\"}]");
                    } catch (Exception e) {
                        return textResult(req.uri(), "Error: " + e.getMessage());
                    }
                })
        );
    }

    // ─── Prompts ─────────────────────────────────────────────────────────────

    @Bean
    public List<McpServerFeatures.SyncPromptSpecification> therapyPrompts() {
        return List.of(
            new McpServerFeatures.SyncPromptSpecification(
                new McpSchema.Prompt("thought_analysis",
                    "Analyze a thought record using CBT — identifies distortions and suggests reframes",
                    List.of(
                        new McpSchema.PromptArgument("situation", "The triggering situation", true),
                        new McpSchema.PromptArgument("automaticThought", "The automatic thought", true),
                        new McpSchema.PromptArgument("emotions", "Emotions experienced", true))),
                (exchange, req) -> {
                    Map<String, Object> a = req.arguments();
                    String content = "Analyze this CBT thought record:\n\nSituation: " +
                        a.getOrDefault("situation", "") + "\nAutomatic Thought: " +
                        a.getOrDefault("automaticThought", "") + "\nEmotions: " +
                        a.getOrDefault("emotions", "") +
                        "\n\nIdentify distortions, give compassionate analysis, suggest 2-3 reframing questions.";
                    return new McpSchema.GetPromptResult("CBT Thought Analysis",
                        List.of(new McpSchema.PromptMessage(McpSchema.Role.USER,
                            new McpSchema.TextContent(content))));
                }),

            new McpServerFeatures.SyncPromptSpecification(
                new McpSchema.Prompt("session_summary",
                    "Generate a summary of a completed therapy session",
                    List.of(
                        new McpSchema.PromptArgument("sessionId", "Session ID", true),
                        new McpSchema.PromptArgument("transcript", "Session transcript", true))),
                (exchange, req) -> {
                    Map<String, Object> a = req.arguments();
                    String content = "Summarize this CBT session (ID: " + a.getOrDefault("sessionId", "") +
                        ") in 2-3 sentences covering key topics, progress, and next steps.\n\nTranscript:\n" +
                        a.getOrDefault("transcript", "");
                    return new McpSchema.GetPromptResult("Session Summary",
                        List.of(new McpSchema.PromptMessage(McpSchema.Role.USER,
                            new McpSchema.TextContent(content))));
                }),

            new McpServerFeatures.SyncPromptSpecification(
                new McpSchema.Prompt("weekly_check_in",
                    "Generate a personalized weekly check-in based on the user's progress",
                    List.of(
                        new McpSchema.PromptArgument("userId", "User ID", true),
                        new McpSchema.PromptArgument("sessionsCompleted", "Sessions this week", false),
                        new McpSchema.PromptArgument("diaryEntries", "Diary entries this week", false))),
                (exchange, req) -> {
                    Map<String, Object> a = req.arguments();
                    String content = "Write an encouraging weekly check-in for user " +
                        a.getOrDefault("userId", "") + ". This week: " +
                        a.getOrDefault("sessionsCompleted", "0") + " sessions, " +
                        a.getOrDefault("diaryEntries", "0") +
                        " diary entries. Highlight progress, note patterns, give one tip. Under 150 words.";
                    return new McpSchema.GetPromptResult("Weekly Check-In",
                        List.of(new McpSchema.PromptMessage(McpSchema.Role.USER,
                            new McpSchema.TextContent(content))));
                })
        );
    }
}
