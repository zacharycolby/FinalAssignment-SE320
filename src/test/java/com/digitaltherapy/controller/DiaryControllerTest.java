package com.digitaltherapy.controller;

import com.digitaltherapy.config.CurrentUserHelper;
import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.service.DiaryService;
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
class DiaryControllerTest {

    @Mock DiaryService diaryService;
    @Mock CurrentUserHelper currentUser;
    @InjectMocks DiaryController controller;

    @BeforeEach
    void setUp() {
        when(currentUser.getCurrentUserId()).thenReturn(1L);
    }

    @Test
    void createEntry_returnsCreatedEntry() {
        DiaryEntryRequest request = DiaryEntryRequest.builder()
            .situation("test").automaticThought("thought").emotions("anxious").build();
        DiaryEntryResponse response = DiaryEntryResponse.builder().id(1L).situation("test").build();
        when(diaryService.createEntry(1L, request)).thenReturn(response);

        ResponseEntity<DiaryEntryResponse> result = controller.createEntry(request);

        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody().getId()).isEqualTo(1L);
    }

    @Test
    void getEntries_returnsListForCurrentUser() {
        DiaryEntryResponse entry = DiaryEntryResponse.builder().id(2L).build();
        when(diaryService.getUserEntries(1L)).thenReturn(List.of(entry));

        ResponseEntity<List<DiaryEntryResponse>> result = controller.getEntries();

        assertThat(result.getBody()).hasSize(1);
        assertThat(result.getBody().get(0).getId()).isEqualTo(2L);
    }

    @Test
    void getEntry_returnsSpecificEntry() {
        DiaryEntryResponse entry = DiaryEntryResponse.builder().id(3L).build();
        when(diaryService.getEntry(1L, 3L)).thenReturn(entry);

        ResponseEntity<DiaryEntryResponse> result = controller.getEntry(3L);

        assertThat(result.getBody().getId()).isEqualTo(3L);
    }

    @Test
    void deleteEntry_returnsNoContent() {
        doNothing().when(diaryService).deleteEntry(1L, 5L);

        ResponseEntity<Void> result = controller.deleteEntry(5L);

        assertThat(result.getStatusCode().value()).isEqualTo(204);
        verify(diaryService).deleteEntry(1L, 5L);
    }

    @Test
    void getInsights_returnsInsightsDto() {
        DiaryInsightsDto insights = DiaryInsightsDto.builder().totalEntries(10).build();
        when(diaryService.getInsights(1L)).thenReturn(insights);

        ResponseEntity<DiaryInsightsDto> result = controller.getInsights();

        assertThat(result.getBody().getTotalEntries()).isEqualTo(10);
    }
}
