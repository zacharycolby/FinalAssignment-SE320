package com.digitaltherapy.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    private final AnthropicChatModel chatModel;

    private static final String THERAPY_SYSTEM_PROMPT = """
        You are a compassionate, evidence-based AI therapy assistant specializing in
        Cognitive Behavioral Therapy (CBT). Your role is to:
        - Guide users through CBT exercises and thought records
        - Help identify cognitive distortions in their thinking
        - Suggest reframing techniques for negative thought patterns
        - Provide psychoeducation about mental health concepts
        - Offer crisis resources when needed
        
        Always maintain a warm, non-judgmental tone. Never diagnose or replace
        professional therapy. If someone expresses suicidal ideation or immediate danger,
        always direct them to emergency services (911) or the 988 Suicide & Crisis Lifeline.
        
        Base all interventions on evidence-based CBT principles.
        """;

    public String chat(String userMessage, List<String[]> history) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(THERAPY_SYSTEM_PROMPT));

        for (String[] exchange : history) {
            messages.add(new UserMessage(exchange[0]));
            messages.add(new AssistantMessage(exchange[1]));
        }
        messages.add(new UserMessage(userMessage));

        try {
            return chatModel.call(new Prompt(messages))
                .getResult()
                .getOutput()
                .getText();
        } catch (Exception e) {
            log.error("AI chat error: {}", e.getMessage());
            return "I'm having trouble connecting right now. Please try again in a moment.";
        }
    }

    public String analyzeThought(String situation, String automaticThought, String emotions) {
        String prompt = String.format("""
            Analyze this thought record using CBT principles:
            
            Situation: %s
            Automatic Thought: %s
            Emotions: %s
            
            Please provide:
            1. Identification of cognitive distortions present (from the list: All-or-Nothing Thinking,
               Overgeneralization, Mental Filter, Disqualifying the Positive, Jumping to Conclusions,
               Catastrophizing, Emotional Reasoning, Should Statements, Labeling, Personalization)
            2. A compassionate analysis of the thought pattern
            3. Two or three reframing prompts to help challenge these thoughts
            
            Format your response as JSON with keys: "distortions" (array of distortion names),
            "analysis" (string), "reframingPrompts" (array of strings).
            Respond only with valid JSON, no markdown.
            """, situation, automaticThought, emotions);

        try {
            return chatModel.call(prompt);
        } catch (Exception e) {
            log.error("AI thought analysis error: {}", e.getMessage());
            return "{\"distortions\":[],\"analysis\":\"Analysis unavailable\",\"reframingPrompts\":[]}";
        }
    }

    public String generateSessionSummary(String conversationHistory) {
        String prompt = String.format("""
            Summarize this CBT therapy session in 2-3 sentences. Focus on:
            - Key topics discussed
            - Progress made
            - Recommended next steps
            
            Session transcript:
            %s
            """, conversationHistory);

        try {
            return chatModel.call(prompt);
        } catch (Exception e) {
            log.error("Summary generation error: {}", e.getMessage());
            return "Session completed successfully.";
        }
    }

    public String detectCrisisRisk(String text) {
        String prompt = String.format("""
            Analyze the following text for crisis indicators. Respond with JSON only:
            {
              "riskLevel": "LOW|MEDIUM|HIGH|CRITICAL",
              "requiresImmediate": true|false,
              "indicators": ["list", "of", "specific", "indicators"],
              "recommendedAction": "brief recommendation"
            }
            
            Text: %s
            """, text);

        try {
            return chatModel.call(prompt);
        } catch (Exception e) {
            log.error("Crisis detection error: {}", e.getMessage());
            return "{\"riskLevel\":\"UNKNOWN\",\"requiresImmediate\":false,\"indicators\":[],\"recommendedAction\":\"Please seek support\"}";
        }
    }

    public String generateWeeklyInsights(String weekData) {
        String prompt = String.format("""
            Based on this week's therapy data, provide a brief, encouraging weekly check-in summary
            highlighting patterns, progress, and one specific recommendation for next week.
            Keep it warm and under 150 words.
            
            Data: %s
            """, weekData);

        try {
            return chatModel.call(prompt);
        } catch (Exception e) {
            log.error("Weekly insights error: {}", e.getMessage());
            return "Keep up the great work this week!";
        }
    }
}
