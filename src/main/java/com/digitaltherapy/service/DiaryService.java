package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiaryService {

    private final DiaryEntryRepository diaryEntryRepository;
    private final CognitiveDistortionRepository distortionRepository;
    private final UserRepository userRepository;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public DiaryEntryResponse createEntry(Long userId, DiaryEntryRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        DiaryEntry entry = DiaryEntry.builder()
            .user(user)
            .situation(request.getSituation())
            .automaticThought(request.getAutomaticThought())
            .emotions(request.getEmotions())
            .build();

        String aiJson = aiService.analyzeThought(
            request.getSituation(), request.getAutomaticThought(), request.getEmotions());

        List<DistortionSuggestion> suggestions = new ArrayList<>();
        String analysis = "Analysis pending";
        String reframingPrompts = "";

        try {
            JsonNode json = objectMapper.readTree(aiJson);
            analysis = json.get("analysis").asText();
            JsonNode reframingNode = json.get("reframingPrompts");
            List<String> prompts = new ArrayList<>();
            if (reframingNode != null && reframingNode.isArray()) {
                reframingNode.forEach(p -> prompts.add(p.asText()));
            }
            reframingPrompts = String.join("|", prompts);

            JsonNode distortionsNode = json.get("distortions");
            List<CognitiveDistortion> all = distortionRepository.findAll();
            if (distortionsNode != null && distortionsNode.isArray()) {
                distortionsNode.forEach(d -> {
                    String name = d.asText();
                    all.stream().filter(cd -> cd.getName().equalsIgnoreCase(name)).findFirst()
                        .ifPresent(cd -> suggestions.add(
                            DistortionSuggestion.builder()
                                .distortionId(cd.getId()).name(cd.getName()).confidence(0.85).build()));
                });
            }
        } catch (Exception e) {
            log.warn("Could not parse AI analysis: {}", e.getMessage());
        }

        entry.setAiAnalysis(analysis);
        entry.setReframingPrompts(reframingPrompts);
        entry = diaryEntryRepository.save(entry);

        return buildResponse(entry, suggestions);
    }

    public List<DiaryEntryResponse> getUserEntries(Long userId) {
        return diaryEntryRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .map(e -> buildResponse(e, List.of()))
            .collect(Collectors.toList());
    }

    public DiaryEntryResponse getEntry(Long userId, Long entryId) {
        DiaryEntry entry = diaryEntryRepository.findById(entryId)
            .orElseThrow(() -> new RuntimeException("Entry not found"));
        if (!entry.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        return buildResponse(entry, List.of());
    }

    @Transactional
    public void deleteEntry(Long userId, Long entryId) {
        DiaryEntry entry = diaryEntryRepository.findById(entryId)
            .orElseThrow(() -> new RuntimeException("Entry not found"));
        if (!entry.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        diaryEntryRepository.delete(entry);
    }

    public DiaryInsightsDto getInsights(Long userId) {
        List<DiaryEntry> entries = diaryEntryRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return DiaryInsightsDto.builder()
            .totalEntries(entries.size())
            .commonDistortions(List.of("Catastrophizing", "All-or-Nothing Thinking"))
            .aiInsightSummary("Keep journaling regularly — it helps identify patterns over time.")
            .averageEmotionalIntensity(6.2)
            .build();
    }

    private DiaryEntryResponse buildResponse(DiaryEntry entry, List<DistortionSuggestion> suggestions) {
        return DiaryEntryResponse.builder()
            .id(entry.getId())
            .situation(entry.getSituation())
            .automaticThought(entry.getAutomaticThought())
            .emotions(entry.getEmotions())
            .aiAnalysis(entry.getAiAnalysis())
            .reframingPrompts(entry.getReframingPrompts())
            .distortions(suggestions)
            .createdAt(entry.getCreatedAt())
            .build();
    }
}
