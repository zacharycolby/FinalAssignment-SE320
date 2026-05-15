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
class CrisisServiceTest {

    @Mock SafetyPlanRepository safetyPlanRepository;
    @Mock CopingStrategyRepository copingStrategyRepository;
    @Mock UserRepository userRepository;
    @Mock AiService aiService;

    @InjectMocks CrisisService crisisService;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = User.builder().id(1L).username("testuser").email("t@t.com").build();
    }

    @Test
    void getCopingStrategies_returnsList() {
        CopingStrategy strategy = CopingStrategy.builder()
            .id(1L).title("Deep Breathing").description("Breathe deeply").category("RELAXATION").build();
        when(copingStrategyRepository.findAll()).thenReturn(List.of(strategy));

        List<CopingStrategyDto> result = crisisService.getCopingStrategies();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Deep Breathing");
    }

    @Test
    void getCopingStrategies_emptyList() {
        when(copingStrategyRepository.findAll()).thenReturn(List.of());
        assertThat(crisisService.getCopingStrategies()).isEmpty();
    }

    @Test
    void getSafetyPlan_noPlan_returnsEmpty() {
        when(safetyPlanRepository.findByUserId(1L)).thenReturn(Optional.empty());
        SafetyPlanDto result = crisisService.getSafetyPlan(1L);
        assertThat(result.getId()).isNull();
    }

    @Test
    void getSafetyPlan_existingPlan_returnsDto() {
        SafetyPlan plan = SafetyPlan.builder()
            .id(1L).user(testUser).warningSigns("Feeling hopeless")
            .internalCopingStrategies("Deep breathing").socialContacts("Call mom")
            .professionalContacts("Dr. Smith").safeEnvironment("Remove scissors").build();
        when(safetyPlanRepository.findByUserId(1L)).thenReturn(Optional.of(plan));

        SafetyPlanDto result = crisisService.getSafetyPlan(1L);

        assertThat(result.getWarningSigns()).isEqualTo("Feeling hopeless");
        assertThat(result.getSocialContacts()).isEqualTo("Call mom");
    }

    @Test
    void updateSafetyPlan_newPlan_creates() {
        SafetyPlanDto dto = SafetyPlanDto.builder()
            .warningSigns("Isolation").internalCopingStrategies("Walk")
            .socialContacts("Friend").professionalContacts("Therapist")
            .safeEnvironment("Safe home").build();
        SafetyPlan saved = SafetyPlan.builder().id(1L).user(testUser)
            .warningSigns("Isolation").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(safetyPlanRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(safetyPlanRepository.save(any())).thenReturn(saved);

        SafetyPlanDto result = crisisService.updateSafetyPlan(1L, dto);
        assertThat(result).isNotNull();
    }

    @Test
    void updateSafetyPlan_existingPlan_updates() {
        SafetyPlan existing = SafetyPlan.builder().id(1L).user(testUser)
            .warningSigns("Old signs").build();
        SafetyPlanDto dto = SafetyPlanDto.builder()
            .warningSigns("New signs").internalCopingStrategies("Walk")
            .socialContacts("Friend").professionalContacts("Therapist")
            .safeEnvironment("Safe").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(safetyPlanRepository.findByUserId(1L)).thenReturn(Optional.of(existing));
        when(safetyPlanRepository.save(any())).thenReturn(existing);

        crisisService.updateSafetyPlan(1L, dto);
        verify(safetyPlanRepository).save(any());
    }

    @Test
    void detectCrisis_lowRisk_parsesCorrectly() {
        when(aiService.detectCrisisRisk(any())).thenReturn(
            "{\"riskLevel\":\"LOW\",\"requiresImmediate\":false,\"indicators\":[],\"recommendedAction\":\"Monitor\"}");

        CrisisDetectionResult result = crisisService.detectCrisis("I feel a bit sad");

        assertThat(result.getRiskLevel()).isEqualTo("LOW");
        assertThat(result.isRequiresImmediate()).isFalse();
    }

    @Test
    void detectCrisis_invalidJson_returnsUnknown() {
        when(aiService.detectCrisisRisk(any())).thenReturn("not json");
        CrisisDetectionResult result = crisisService.detectCrisis("some text");
        assertThat(result.getRiskLevel()).isEqualTo("UNKNOWN");
    }

    @Test
    void detectCrisis_highRisk_setsImmediate() {
        when(aiService.detectCrisisRisk(any())).thenReturn(
            "{\"riskLevel\":\"CRITICAL\",\"requiresImmediate\":true,\"indicators\":[\"suicidal ideation\"],\"recommendedAction\":\"Call 988\"}");

        CrisisDetectionResult result = crisisService.detectCrisis("I want to end it all");

        assertThat(result.getRiskLevel()).isEqualTo("CRITICAL");
        assertThat(result.isRequiresImmediate()).isTrue();
        assertThat(result.getIndicators()).contains("suicidal ideation");
    }
}
