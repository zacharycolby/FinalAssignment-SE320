package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@Tag(name = "Progress", description = "Progress tracking and weekly insights")
@SecurityRequirement(name = "bearerAuth")
public class ProgressController {

    private final ProgressService progressService;
    private final CurrentUserHelper currentUser;

    @GetMapping("/weekly")
    @Operation(summary = "Get weekly progress metrics")
    public ResponseEntity<WeeklyProgressDto> getWeekly() {
        return ResponseEntity.ok(progressService.getWeeklyProgress(currentUser.getCurrentUserId()));
    }

    @GetMapping("/insights")
    @Operation(summary = "Get AI-generated weekly insights")
    public ResponseEntity<String> getInsights() {
        return ResponseEntity.ok(progressService.getWeeklyInsights(currentUser.getCurrentUserId()));
    }
}
