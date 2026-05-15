package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.DiaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
@Tag(name = "Thought Diary", description = "CBT thought diary with AI distortion detection")
@SecurityRequirement(name = "bearerAuth")
public class DiaryController {

    private final DiaryService diaryService;
    private final CurrentUserHelper currentUser;

    @PostMapping
    @Operation(summary = "Create a new diary entry with AI analysis")
    public ResponseEntity<DiaryEntryResponse> createEntry(@RequestBody DiaryEntryRequest request) {
        return ResponseEntity.ok(diaryService.createEntry(currentUser.getCurrentUserId(), request));
    }

    @GetMapping
    @Operation(summary = "Get all diary entries for current user")
    public ResponseEntity<List<DiaryEntryResponse>> getEntries() {
        return ResponseEntity.ok(diaryService.getUserEntries(currentUser.getCurrentUserId()));
    }

    @GetMapping("/{entryId}")
    @Operation(summary = "Get a specific diary entry")
    public ResponseEntity<DiaryEntryResponse> getEntry(@PathVariable Long entryId) {
        return ResponseEntity.ok(diaryService.getEntry(currentUser.getCurrentUserId(), entryId));
    }

    @DeleteMapping("/{entryId}")
    @Operation(summary = "Delete a diary entry")
    public ResponseEntity<Void> deleteEntry(@PathVariable Long entryId) {
        diaryService.deleteEntry(currentUser.getCurrentUserId(), entryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/insights")
    @Operation(summary = "Get AI-generated insights on diary patterns")
    public ResponseEntity<DiaryInsightsDto> getInsights() {
        return ResponseEntity.ok(diaryService.getInsights(currentUser.getCurrentUserId()));
    }
}
