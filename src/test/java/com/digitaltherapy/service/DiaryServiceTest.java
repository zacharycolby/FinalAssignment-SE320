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
class DiaryServiceTest {

    @Mock DiaryEntryRepository diaryEntryRepository;
    @Mock CognitiveDistortionRepository distortionRepository;
    @Mock UserRepository userRepository;
    @Mock AiService aiService;

    @InjectMocks DiaryService diaryService;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = User.builder().id(1L).username("testuser").email("t@t.com").build();
    }

    @Test
    void createEntry_success() {
        DiaryEntryRequest req = DiaryEntryRequest.builder()
            .situation("Work meeting").automaticThought("I'll fail").emotions("anxious").build();

        DiaryEntry savedEntry = DiaryEntry.builder()
            .id(1L).user(testUser).situation("Work meeting")
            .automaticThought("I'll fail").emotions("anxious")
            .aiAnalysis("Analysis here").reframingPrompts("Try this").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(aiService.analyzeThought(any(), any(), any()))
            .thenReturn("{\"analysis\":\"You are catastrophizing\",\"reframingPrompts\":[\"What evidence supports this?\"],\"distortions\":[]}");
        when(distortionRepository.findAll()).thenReturn(List.of());
        when(diaryEntryRepository.save(any())).thenReturn(savedEntry);

        DiaryEntryResponse response = diaryService.createEntry(1L, req);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getSituation()).isEqualTo("Work meeting");
    }

    @Test
    void getUserEntries_returnsEmptyList() {
        when(diaryEntryRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        List<DiaryEntryResponse> entries = diaryService.getUserEntries(1L);
        assertThat(entries).isEmpty();
    }

    @Test
    void deleteEntry_unauthorized_throws() {
        User otherUser = User.builder().id(2L).username("other").build();
        DiaryEntry entry = DiaryEntry.builder().id(1L).user(otherUser).build();
        when(diaryEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThatThrownBy(() -> diaryService.deleteEntry(1L, 1L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Unauthorized");
    }

    @Test
    void getEntry_notFound_throws() {
        when(diaryEntryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> diaryService.getEntry(1L, 99L))
            .isInstanceOf(RuntimeException.class);
    }
}
