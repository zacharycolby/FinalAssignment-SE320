package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.CrisisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrisisControllerTest {

    @Mock CrisisService crisisService;
    @Mock CurrentUserHelper currentUser;
    @InjectMocks CrisisController controller;

    @Test
    void detect_returnsDetectionResult() {
        CrisisDetectionResult result = CrisisDetectionResult.builder()
            .riskLevel("LOW").requiresImmediate(false).build();
        when(crisisService.detectCrisis("I feel sad")).thenReturn(result);

        ResponseEntity<CrisisDetectionResult> response = controller.detect(Map.of("text", "I feel sad"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getRiskLevel()).isEqualTo("LOW");
    }

    @Test
    void getCopingStrategies_returnsList() {
        CopingStrategyDto strategy = CopingStrategyDto.builder().id(1L).title("Deep Breathing").build();
        when(crisisService.getCopingStrategies()).thenReturn(List.of(strategy));

        ResponseEntity<List<CopingStrategyDto>> response = controller.getCopingStrategies();

        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getTitle()).isEqualTo("Deep Breathing");
    }

    @Test
    void getSafetyPlan_returnsCurrentUserPlan() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        SafetyPlanDto plan = SafetyPlanDto.builder().id(1L).warningSigns("Isolation").build();
        when(crisisService.getSafetyPlan(1L)).thenReturn(plan);

        ResponseEntity<SafetyPlanDto> response = controller.getSafetyPlan();

        assertThat(response.getBody().getWarningSigns()).isEqualTo("Isolation");
    }

    @Test
    void updateSafetyPlan_returnsUpdatedPlan() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
        SafetyPlanDto dto = SafetyPlanDto.builder().warningSigns("Isolation").build();
        SafetyPlanDto saved = SafetyPlanDto.builder().id(1L).warningSigns("Isolation").build();
        when(crisisService.updateSafetyPlan(1L, dto)).thenReturn(saved);

        ResponseEntity<SafetyPlanDto> response = controller.updateSafetyPlan(dto);

        assertThat(response.getBody().getId()).isEqualTo(1L);
    }

    @Test
    void getResources_returnsAllFiveResources() {
        ResponseEntity<List<Map<String, String>>> response = controller.getResources();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(5);
        assertThat(response.getBody().get(0).get("contact")).isEqualTo("988");
    }
}
