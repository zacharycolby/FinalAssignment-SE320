package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.SafetyPlan;
import com.digitaltherapy.entity.User;
import com.digitaltherapy.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrisisService {

    private final SafetyPlanRepository safetyPlanRepository;
    private final CopingStrategyRepository copingStrategyRepository;
    private final UserRepository userRepository;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CrisisDetectionResult detectCrisis(String text) {
        String json = aiService.detectCrisisRisk(text);
        try {
            JsonNode node = objectMapper.readTree(json);
            List<String> indicators = new ArrayList<>();
            node.get("indicators").forEach(i -> indicators.add(i.asText()));
            return CrisisDetectionResult.builder()
                .riskLevel(node.get("riskLevel").asText())
                .requiresImmediate(node.get("requiresImmediate").asBoolean())
                .indicators(indicators)
                .recommendedAction(node.get("recommendedAction").asText())
                .build();
        } catch (Exception e) {
            log.warn("Could not parse crisis detection: {}", e.getMessage());
            return CrisisDetectionResult.builder()
                .riskLevel("UNKNOWN").requiresImmediate(false)
                .indicators(List.of()).recommendedAction("Please seek support if needed").build();
        }
    }

    public List<CopingStrategyDto> getCopingStrategies() {
        return copingStrategyRepository.findAll().stream()
            .map(c -> CopingStrategyDto.builder()
                .id(c.getId()).title(c.getTitle())
                .description(c.getDescription()).category(c.getCategory()).build())
            .collect(Collectors.toList());
    }

    public SafetyPlanDto getSafetyPlan(Long userId) {
        return safetyPlanRepository.findByUserId(userId)
            .map(this::toDto)
            .orElse(SafetyPlanDto.builder().build());
    }

    @Transactional
    public SafetyPlanDto updateSafetyPlan(Long userId, SafetyPlanDto dto) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        SafetyPlan plan = safetyPlanRepository.findByUserId(userId)
            .orElse(SafetyPlan.builder().user(user).build());

        plan.setWarningSigns(dto.getWarningSigns());
        plan.setInternalCopingStrategies(dto.getInternalCopingStrategies());
        plan.setSocialContacts(dto.getSocialContacts());
        plan.setProfessionalContacts(dto.getProfessionalContacts());
        plan.setSafeEnvironment(dto.getSafeEnvironment());
        plan.setUpdatedAt(LocalDateTime.now());

        return toDto(safetyPlanRepository.save(plan));
    }

    private SafetyPlanDto toDto(SafetyPlan plan) {
        return SafetyPlanDto.builder()
            .id(plan.getId())
            .warningSigns(plan.getWarningSigns())
            .internalCopingStrategies(plan.getInternalCopingStrategies())
            .socialContacts(plan.getSocialContacts())
            .professionalContacts(plan.getProfessionalContacts())
            .safeEnvironment(plan.getSafeEnvironment())
            .updatedAt(plan.getUpdatedAt()).build();
    }
}
