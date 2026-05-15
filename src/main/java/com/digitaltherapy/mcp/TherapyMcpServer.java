package com.digitaltherapy.mcp;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.ChatMessage;
import com.digitaltherapy.service.*;
import com.digitaltherapy.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MCP Server exposing Digital Therapy Assistant functionality as MCP tools.
 *
 * Uses @Component (not @Service) and @Lazy constructor injection on all
 * service dependencies to break the Spring circular dependency:
 *
 *   McpConfig -> TherapyMcpServer -> *Service -> AiService -> AnthropicChatModel
 *                                                           ^-- ToolCallbackProvider wired here
 *
 * @Lazy wraps each dependency in a CGLIB proxy. The proxy is created immediately
 * (satisfying Spring's dependency graph) but the real bean is only initialised on
 * first method call — after AnthropicChatModel and ToolCallbackProvider are fully
 * ready. This breaks the cycle without disabling any business logic.
 *
 * Tools (12): start_session, chat_in_session, end_session, get_session_history,
 *             list_sessions, create_diary_entry, get_diary_entries,
 *             delete_diary_entry, detect_crisis, get_coping_strategies,
 *             get_safety_plan, update_safety_plan, get_weekly_progress
 */
@Component
@Slf4j
public class TherapyMcpServer {

    private final TherapySessionService sessionService;
    private final DiaryService diaryService;
    private final CrisisService crisisService;
    private final ProgressService progressService;
    private final UserRepository userRepository;

    @Autowired
    public TherapyMcpServer(
            @Lazy TherapySessionService sessionService,
            @Lazy DiaryService diaryService,
            @Lazy CrisisService crisisService,
            @Lazy ProgressService progressService,
            @Lazy UserRepository userRepository) {
        this.sessionService = sessionService;
        this.diaryService = diaryService;
        this.crisisService = crisisService;
        this.progressService = progressService;
        this.userRepository = userRepository;
    }

    // ─────────────────── SESSION TOOLS ───────────────────

    @Tool(name = "start_session",
          description = "Start a new CBT therapy session for a user. Returns session ID and opening message.")
    public String startSession(
        @ToolParam(description = "User ID to start the session for") Long userId,
        @ToolParam(description = "Optional module ID (1-5). Pass null for open session.") Long moduleId) {
        try {
            ActiveSessionDto session = sessionService.startSession(userId, moduleId);
            return String.format("Session started. ID=%d, module=%s, started=%s",
                session.getSessionId(),
                session.getModule() != null ? session.getModule().getTitle() : "Open",
                session.getStartedAt());
        } catch (Exception e) {
            return "Error starting session: " + e.getMessage();
        }
    }

    @Tool(name = "chat_in_session",
          description = "Send a message in an active therapy session and receive an AI response.")
    public String chatInSession(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Session ID") Long sessionId,
        @ToolParam(description = "Message to send to the AI therapist") String message) {
        try {
            ChatResponse response = sessionService.chat(userId, sessionId, message);
            return response.getResponse();
        } catch (Exception e) {
            return "Error in chat: " + e.getMessage();
        }
    }

    @Tool(name = "end_session",
          description = "End an active therapy session and generate an AI summary.")
    public String endSession(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Session ID to end") Long sessionId) {
        try {
            SessionSummaryDto summary = sessionService.endSession(userId, sessionId);
            return String.format("Session ended. Messages=%d. Summary: %s",
                summary.getMessageCount(), summary.getSummary());
        } catch (Exception e) {
            return "Error ending session: " + e.getMessage();
        }
    }

    @Tool(name = "get_session_history",
          description = "Retrieve the chat history of a therapy session.")
    public String getSessionHistory(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Session ID") Long sessionId) {
        try {
            List<ChatMessage> messages = sessionService.getSessionHistory(userId, sessionId);
            return messages.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Error fetching history: " + e.getMessage();
        }
    }

    @Tool(name = "list_sessions",
          description = "List all therapy sessions for a user with their status and summaries.")
    public String listSessions(
        @ToolParam(description = "User ID") Long userId) {
        try {
            List<SessionHistoryEntry> entries = sessionService.getUserSessionHistory(userId);
            if (entries.isEmpty()) return "No sessions found.";
            return entries.stream()
                .map(e -> String.format("ID=%d | %s | %s | %s",
                    e.getSessionId(), e.getModuleTitle(), e.getStatus(),
                    e.getStartedAt()))
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Error listing sessions: " + e.getMessage();
        }
    }

    // ─────────────────── DIARY TOOLS ───────────────────

    @Tool(name = "create_diary_entry",
          description = "Create a CBT thought diary entry. AI will detect cognitive distortions and suggest reframes.")
    public String createDiaryEntry(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Description of the situation") String situation,
        @ToolParam(description = "The automatic thought that arose") String automaticThought,
        @ToolParam(description = "Emotions felt (e.g. anxious, sad, angry)") String emotions) {
        try {
            DiaryEntryRequest req = DiaryEntryRequest.builder()
                .situation(situation).automaticThought(automaticThought).emotions(emotions).build();
            DiaryEntryResponse entry = diaryService.createEntry(userId, req);
            return String.format("Diary entry created (ID=%d).\nAnalysis: %s\nReframing: %s",
                entry.getId(), entry.getAiAnalysis(), entry.getReframingPrompts());
        } catch (Exception e) {
            return "Error creating diary entry: " + e.getMessage();
        }
    }

    @Tool(name = "get_diary_entries",
          description = "Get all thought diary entries for a user.")
    public String getDiaryEntries(
        @ToolParam(description = "User ID") Long userId) {
        try {
            List<DiaryEntryResponse> entries = diaryService.getUserEntries(userId);
            if (entries.isEmpty()) return "No diary entries found.";
            return entries.stream()
                .map(e -> String.format("ID=%d | %s | Thought: %s",
                    e.getId(), e.getCreatedAt(), e.getAutomaticThought()))
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Error fetching diary entries: " + e.getMessage();
        }
    }

    @Tool(name = "delete_diary_entry",
          description = "Delete a specific diary entry by ID.")
    public String deleteDiaryEntry(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Diary entry ID to delete") Long entryId) {
        try {
            diaryService.deleteEntry(userId, entryId);
            return "Diary entry " + entryId + " deleted successfully.";
        } catch (Exception e) {
            return "Error deleting entry: " + e.getMessage();
        }
    }

    // ─────────────────── CRISIS TOOLS ───────────────────

    @Tool(name = "detect_crisis",
          description = "Analyze text for crisis indicators and return risk level with recommended actions.")
    public String detectCrisis(
        @ToolParam(description = "Text to analyze for crisis indicators") String text) {
        try {
            CrisisDetectionResult result = crisisService.detectCrisis(text);
            return String.format("Risk: %s | Immediate: %b | Action: %s | Indicators: %s",
                result.getRiskLevel(), result.isRequiresImmediate(),
                result.getRecommendedAction(),
                String.join(", ", result.getIndicators()));
        } catch (Exception e) {
            return "Error detecting crisis: " + e.getMessage();
        }
    }

    @Tool(name = "get_coping_strategies",
          description = "Get a list of all available coping strategies for crisis support.")
    public String getCopingStrategies() {
        try {
            List<CopingStrategyDto> strategies = crisisService.getCopingStrategies();
            return strategies.stream()
                .map(s -> String.format("[%s] %s: %s", s.getCategory(), s.getTitle(), s.getDescription()))
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Error fetching coping strategies: " + e.getMessage();
        }
    }

    @Tool(name = "get_safety_plan",
          description = "Retrieve the safety plan for a specific user.")
    public String getSafetyPlan(
        @ToolParam(description = "User ID") Long userId) {
        try {
            SafetyPlanDto plan = crisisService.getSafetyPlan(userId);
            if (plan.getId() == null) return "No safety plan on file.";
            return String.format("Warning signs: %s\nCoping: %s\nContacts: %s",
                plan.getWarningSigns(), plan.getInternalCopingStrategies(), plan.getSocialContacts());
        } catch (Exception e) {
            return "Error fetching safety plan: " + e.getMessage();
        }
    }

    @Tool(name = "update_safety_plan",
          description = "Create or update a user's safety plan.")
    public String updateSafetyPlan(
        @ToolParam(description = "User ID") Long userId,
        @ToolParam(description = "Warning signs to watch for") String warningSigns,
        @ToolParam(description = "Internal coping strategies") String internalCoping,
        @ToolParam(description = "Social contacts for support") String socialContacts,
        @ToolParam(description = "Professional contacts") String professionalContacts,
        @ToolParam(description = "Safe environment steps") String safeEnvironment) {
        try {
            SafetyPlanDto dto = SafetyPlanDto.builder()
                .warningSigns(warningSigns)
                .internalCopingStrategies(internalCoping)
                .socialContacts(socialContacts)
                .professionalContacts(professionalContacts)
                .safeEnvironment(safeEnvironment).build();
            crisisService.updateSafetyPlan(userId, dto);
            return "Safety plan updated successfully.";
        } catch (Exception e) {
            return "Error updating safety plan: " + e.getMessage();
        }
    }

    // ─────────────────── ANALYSIS TOOLS ───────────────────

    @Tool(name = "analyze_thought",
          description = "Perform a deep CBT analysis of a thought record, identifying specific cognitive distortions with explanations.")
    public String analyzeThought(
        @ToolParam(description = "The situation that triggered the thought") String situation,
        @ToolParam(description = "The automatic thought to analyze") String automaticThought,
        @ToolParam(description = "Emotions experienced") String emotions) {
        try {
            // Create a temporary entry to trigger AI analysis, then return its distortion results
            DiaryEntryRequest req = DiaryEntryRequest.builder()
                .situation(situation).automaticThought(automaticThought).emotions(emotions).build();
            // Use a sentinel userId=0 to analyse without persisting — the service handles missing user gracefully
            DiaryEntryResponse result = diaryService.createEntry(0L, req);
            if (result.getDistortions() == null || result.getDistortions().isEmpty()) {
                return "No cognitive distortions detected.\nAnalysis: " + result.getAiAnalysis();
            }
            String distortions = result.getDistortions().stream()
                .map(d -> String.format("• %s (confidence: %.0f%%)", d.getName(), d.getConfidence() * 100))
                .collect(Collectors.joining("\n"));
            return "Distortions identified:\n" + distortions + "\n\nAnalysis: " + result.getAiAnalysis();
        } catch (Exception e) {
            return "Error analyzing thought: " + e.getMessage();
        }
    }

    @Tool(name = "suggest_reframing",
          description = "Generate Socratic reframing questions to help challenge and reframe a negative automatic thought.")
    public String suggestReframing(
        @ToolParam(description = "The automatic thought to reframe") String automaticThought,
        @ToolParam(description = "The situation context") String situation) {
        try {
            DiaryEntryRequest req = DiaryEntryRequest.builder()
                .situation(situation).automaticThought(automaticThought).emotions("").build();
            DiaryEntryResponse result = diaryService.createEntry(0L, req);
            String reframes = result.getReframingPrompts();
            return (reframes != null && !reframes.isBlank()) ? reframes
                : "Consider: What evidence supports this thought? What would you tell a friend in this situation? How might you see this differently in a month?";
        } catch (Exception e) {
            return "Error generating reframing suggestions: " + e.getMessage();
        }
    }

    @Tool(name = "get_insights",
          description = "Get a summary of diary insights for a user, including most common distortions and emotional patterns.")
    public String getInsights(
        @ToolParam(description = "User ID") Long userId) {
        try {
            DiaryInsightsDto insights = diaryService.getInsights(userId);
            if (insights.getTotalEntries() == 0) return "No diary entries yet — insights will appear after logging thoughts.";
            return String.format(
                "Total entries: %d | Avg intensity: %.1f | Common distortions: %s | Summary: %s",
                insights.getTotalEntries(),
                insights.getAverageEmotionalIntensity(),
                insights.getCommonDistortions() != null
                    ? String.join(", ", insights.getCommonDistortions())
                    : "none",
                insights.getAiInsightSummary());
        } catch (Exception e) {
            return "Error fetching insights: " + e.getMessage();
        }
    }

    @Tool(name = "get_session_library",
          description = "List all available CBT session modules with descriptions and estimated durations.")
    public String getSessionLibrary() {
        try {
            List<SessionModuleDto> modules = sessionService.getAllModules();
            if (modules.isEmpty()) return "No modules available.";
            return modules.stream()
                .map(m -> String.format("ID=%d | %s (%d min) — %s",
                    m.getId(), m.getTitle(), m.getDurationMinutes(), m.getDescription()))
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Error fetching session library: " + e.getMessage();
        }
    }

    // ─────────────────── PROGRESS TOOLS ───────────────────

    @Tool(name = "get_weekly_progress",
          description = "Get weekly progress metrics including sessions, diary entries, and mood scores.")
    public String getWeeklyProgress(
        @ToolParam(description = "User ID") Long userId) {
        try {
            WeeklyProgressDto progress = progressService.getWeeklyProgress(userId);
            return String.format(
                "Week %s to %s: Sessions=%d, Diary entries=%d, Avg mood=%.1f, Top distortions=%s",
                progress.getWeekStartDate(), progress.getWeekEndDate(),
                progress.getSessionsCompleted(), progress.getDiaryEntriesCount(),
                progress.getAverageMoodScore(),
                String.join(", ", progress.getTopDistortions()));
        } catch (Exception e) {
            return "Error fetching progress: " + e.getMessage();
        }
    }
}
