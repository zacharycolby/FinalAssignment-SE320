package com.digitaltherapy.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock AnthropicChatModel chatModel;
    @InjectMocks AiService aiService;

    private ChatResponse mockResponse(String text) {
        AssistantMessage msg = new AssistantMessage(text);
        Generation gen = new Generation(msg);
        return new ChatResponse(List.of(gen));
    }

    @Test
    void chat_returnsResponse() {
        when(chatModel.call(any(Prompt.class))).thenReturn(mockResponse("Hello there!"));
        String result = aiService.chat("Hi", List.of());
        assertThat(result).isEqualTo("Hello there!");
    }

    @Test
void chat_withHistory_includesHistory() {
    when(chatModel.call(any(Prompt.class))).thenReturn(mockResponse("Follow-up response"));
    String[] pair = new String[]{"Previous message", "Previous response"};
    List<String[]> history = new java.util.ArrayList<>();
    history.add(pair);
    String result = aiService.chat("New message", history);
    assertThat(result).isEqualTo("Follow-up response");
}

    @Test
    void chat_onException_returnsFallback() {
        when(chatModel.call(any(Prompt.class))).thenThrow(new RuntimeException("API error"));
        String result = aiService.chat("Hi", List.of());
        assertThat(result).contains("trouble connecting");
    }

    @Test
    void analyzeThought_returnsJson() {
        when(chatModel.call(anyString())).thenReturn(
            "{\"distortions\":[\"Catastrophizing\"],\"analysis\":\"You are catastrophizing\",\"reframingPrompts\":[\"Is this really that bad?\"]}");

        String result = aiService.analyzeThought("Work meeting", "I will fail", "anxious");
        assertThat(result).contains("Catastrophizing");
    }

    @Test
    void analyzeThought_onException_returnsFallbackJson() {
        when(chatModel.call(anyString())).thenThrow(new RuntimeException("API error"));
        String result = aiService.analyzeThought("situation", "thought", "emotions");
        assertThat(result).contains("distortions");
    }

    @Test
    void generateSessionSummary_returnsText() {
        when(chatModel.call(anyString())).thenReturn("Great session focused on CBT techniques.");
        String result = aiService.generateSessionSummary("USER: Hi\nASSISTANT: Hello");
        assertThat(result).contains("session");
    }

    @Test
    void generateSessionSummary_onException_returnsFallback() {
        when(chatModel.call(anyString())).thenThrow(new RuntimeException("error"));
        String result = aiService.generateSessionSummary("transcript");
        assertThat(result).isEqualTo("Session completed successfully.");
    }

    @Test
    void detectCrisisRisk_returnsJson() {
        when(chatModel.call(anyString())).thenReturn(
            "{\"riskLevel\":\"LOW\",\"requiresImmediate\":false,\"indicators\":[],\"recommendedAction\":\"Monitor\"}");
        String result = aiService.detectCrisisRisk("I feel sad");
        assertThat(result).contains("riskLevel");
    }

    @Test
    void detectCrisisRisk_onException_returnsFallback() {
        when(chatModel.call(anyString())).thenThrow(new RuntimeException("error"));
        String result = aiService.detectCrisisRisk("text");
        assertThat(result).contains("UNKNOWN");
    }

    @Test
    void generateWeeklyInsights_returnsText() {
        when(chatModel.call(anyString())).thenReturn("You had a productive week!");
        String result = aiService.generateWeeklyInsights("Sessions: 3, Diary: 5");
        assertThat(result).contains("week");
    }

    @Test
    void generateWeeklyInsights_onException_returnsFallback() {
        when(chatModel.call(anyString())).thenThrow(new RuntimeException("error"));
        String result = aiService.generateWeeklyInsights("data");
        assertThat(result).contains("great work");
    }
}
