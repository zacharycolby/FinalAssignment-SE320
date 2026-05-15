package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.ProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressControllerTest {

    @Mock ProgressService progressService;
    @Mock CurrentUserHelper currentUser;
    @InjectMocks ProgressController controller;

    @BeforeEach
    void setUp() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
    }

    @Test
    void getWeekly_returnsProgressDto() {
        WeeklyProgressDto dto = WeeklyProgressDto.builder()
            .sessionsCompleted(3).diaryEntriesCount(5).build();
        when(progressService.getWeeklyProgress(1L)).thenReturn(dto);

        ResponseEntity<WeeklyProgressDto> response = controller.getWeekly();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getSessionsCompleted()).isEqualTo(3);
        assertThat(response.getBody().getDiaryEntriesCount()).isEqualTo(5);
    }

    @Test
    void getInsights_returnsInsightString() {
        when(progressService.getWeeklyInsights(1L)).thenReturn("Great week! Keep it up.");

        ResponseEntity<String> response = controller.getInsights();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).contains("Great week");
    }
}
