package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ComprehensionAiResponse(
    @JsonProperty("spoken_transcript") String spokenTranscript,
    @JsonProperty("is_correct") Boolean isCorrect,
    @JsonProperty("score") Double score,
    @JsonProperty("ai_feedback") String aiFeedback
) {}
