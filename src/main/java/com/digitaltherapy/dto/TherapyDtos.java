package com.digitaltherapy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

public class TherapyDtos {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SessionModuleDto {
        private Long id;
        private String title;
        private String description;
        private Integer durationMinutes;
        private String category;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ActiveSessionDto {
        private Long sessionId;
        private Long userId;
        private SessionModuleDto module;
        private String status;
        private LocalDateTime startedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatRequest {
        private String message;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatResponse {
        private String response;
        private LocalDateTime timestamp;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SessionSummaryDto {
        private Long sessionId;
        private String summary;
        private LocalDateTime endedAt;
        private int messageCount;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SessionHistoryEntry {
        private Long sessionId;
        private String moduleTitle;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime endedAt;
        private String summary;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DiaryEntryRequest {
        private String situation;
        private String automaticThought;
        private String emotions;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DiaryEntryResponse {
        private Long id;
        private String situation;
        private String automaticThought;
        private String emotions;
        private String aiAnalysis;
        private String reframingPrompts;
        private List<DistortionSuggestion> distortions;
        private LocalDateTime createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DistortionSuggestion {
        private Long distortionId;
        private String name;
        private double confidence;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class WeeklyProgressDto {
        private int sessionsCompleted;
        private int diaryEntriesCount;
        private double averageMoodScore;
        private List<String> topDistortions;
        private String weekStartDate;
        private String weekEndDate;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CrisisDetectionResult {
        private String riskLevel;
        private boolean requiresImmediate;
        private List<String> indicators;
        private String recommendedAction;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SafetyPlanDto {
        private Long id;
        private String warningSigns;
        private String internalCopingStrategies;
        private String socialContacts;
        private String professionalContacts;
        private String safeEnvironment;
        private LocalDateTime updatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CopingStrategyDto {
        private Long id;
        private String title;
        private String description;
        private String category;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DiaryInsightsDto {
        private int totalEntries;
        private List<String> commonDistortions;
        private String aiInsightSummary;
        private double averageEmotionalIntensity;
    }
}
