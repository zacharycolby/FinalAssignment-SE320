package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.CrisisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crisis")
@RequiredArgsConstructor
@Tag(name = "Crisis Support", description = "Crisis detection, coping strategies, and safety planning")
@SecurityRequirement(name = "bearerAuth")
public class CrisisController {

    private final CrisisService crisisService;
    private final CurrentUserHelper currentUser;

    @PostMapping("/detect")
    @Operation(summary = "Detect crisis risk in text")
    public ResponseEntity<CrisisDetectionResult> detect(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(crisisService.detectCrisis(body.get("text")));
    }

    @GetMapping("/coping-strategies")
    @Operation(summary = "Get all coping strategies")
    public ResponseEntity<List<CopingStrategyDto>> getCopingStrategies() {
        return ResponseEntity.ok(crisisService.getCopingStrategies());
    }

    @GetMapping("/safety-plan")
    @Operation(summary = "Get the user's safety plan")
    public ResponseEntity<SafetyPlanDto> getSafetyPlan() {
        return ResponseEntity.ok(crisisService.getSafetyPlan(currentUser.getCurrentUserId()));
    }

    @PutMapping("/safety-plan")
    @Operation(summary = "Create or update the user's safety plan")
    public ResponseEntity<SafetyPlanDto> updateSafetyPlan(@RequestBody SafetyPlanDto dto) {
        return ResponseEntity.ok(crisisService.updateSafetyPlan(currentUser.getCurrentUserId(), dto));
    }

    @GetMapping("/resources")
    @Operation(summary = "Get emergency crisis resources")
    public ResponseEntity<List<Map<String, String>>> getResources() {
        return ResponseEntity.ok(List.of(
            Map.of("name", "988 Suicide & Crisis Lifeline", "contact", "988", "type", "PHONE"),
            Map.of("name", "Crisis Text Line", "contact", "Text HOME to 741741", "type", "TEXT"),
            Map.of("name", "Emergency Services", "contact", "911", "type", "PHONE"),
            Map.of("name", "NAMI Helpline", "contact", "1-800-950-6264", "type", "PHONE"),
            Map.of("name", "SAMHSA National Helpline", "contact", "1-800-662-4357", "type", "PHONE")
        ));
    }
}
