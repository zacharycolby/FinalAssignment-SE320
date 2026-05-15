package com.digitaltherapy.service;

import com.digitaltherapy.dto.TherapyDtos.*;
import com.digitaltherapy.entity.*;
import com.digitaltherapy.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiaryServiceExtendedTest {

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
    void createEntry_withDistortions_mapsDistortions() {
        CognitiveDistortion distortion = CognitiveDistortion.builder()
            .id(1L).name("Catastrophizing").description("desc").build();
        DiaryEntry savedEntry = DiaryEntry.builder()
            .id(1L).user(testUser).situation("Work").automaticThought("I will fail")
            .emotions("anxious").aiAnalysis("You are catastrophizing")
            .reframingPrompts("Is it really that bad?").createdAt(LocalDateTime.now()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(aiService.analyzeThought(any(), any(), any())).thenReturn(
            "{\"analysis\":\"You are catastrophizing\",\"reframingPrompts\":[\"Is it really that bad?\"],\"distortions\":[\"Catastrophizing\"]}");
        when(distortionRepository.findAll()).thenReturn(List.of(distortion));
        when(diaryEntryRepository.save(any())).thenReturn(savedEntry);

        DiaryEntryResponse result = diaryService.createEntry(1L,
            DiaryEntryRequest.builder().situation("Work")
                .automaticThought("I will fail").emotions("anxious").build());

        assertThat(result.getDistortions()).hasSize(1);
        assertThat(result.getDistortions().get(0).getName()).isEqualTo("Catastrophizing");
    }

    @Test
    void createEntry_withInvalidJson_stillSaves() {
        DiaryEntry savedEntry = DiaryEntry.builder()
            .id(1L).user(testUser).situation("Work").automaticThought("thought")
            .emotions("sad").aiAnalysis("Analysis pending").createdAt(LocalDateTime.now()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(aiService.analyzeThought(any(), any(), any())).thenReturn("not valid json");
        lenient().when(distortionRepository.findAll()).thenReturn(List.of());
        when(diaryEntryRepository.save(any())).thenReturn(savedEntry);

        DiaryEntryResponse result = diaryService.createEntry(1L,
            DiaryEntryRequest.builder().situation("Work")
                .automaticThought("thought").emotions("sad").build());

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getEntry_unauthorized_throws() {
        User other = User.builder().id(2L).build();
        DiaryEntry entry = DiaryEntry.builder().id(1L).user(other).build();
        when(diaryEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThatThrownBy(() -> diaryService.getEntry(1L, 1L))
            .isInstanceOf(RuntimeException.class).hasMessageContaining("Unauthorized");
    }

    @Test
    void getEntry_found_returnsDto() {
        DiaryEntry entry = DiaryEntry.builder()
            .id(1L).user(testUser).situation("Work").automaticThought("I will fail")
            .emotions("anxious").createdAt(LocalDateTime.now()).build();
        when(diaryEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        DiaryEntryResponse result = diaryService.getEntry(1L, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSituation()).isEqualTo("Work");
    }

    @Test
    void getUserEntries_multipleEntries_returnsAll() {
        DiaryEntry e1 = DiaryEntry.builder().id(1L).user(testUser)
            .automaticThought("thought1").createdAt(LocalDateTime.now()).build();
        DiaryEntry e2 = DiaryEntry.builder().id(2L).user(testUser)
            .automaticThought("thought2").createdAt(LocalDateTime.now()).build();
        when(diaryEntryRepository.findByUserIdOrderByCreatedAtDesc(1L))
            .thenReturn(List.of(e1, e2));

        List<DiaryEntryResponse> result = diaryService.getUserEntries(1L);

        assertThat(result).hasSize(2);
    }

    @Test
    void getInsights_returnsDto() {
        when(diaryEntryRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());

        DiaryInsightsDto result = diaryService.getInsights(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTotalEntries()).isEqualTo(0);
        assertThat(result.getAiInsightSummary()).isNotNull();
    }

    @Test
    void deleteEntry_success_callsRepository() {
        DiaryEntry entry = DiaryEntry.builder().id(1L).user(testUser).build();
        when(diaryEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        doNothing().when(diaryEntryRepository).delete(entry);

        diaryService.deleteEntry(1L, 1L);

        verify(diaryEntryRepository).delete(entry);
    }
}
