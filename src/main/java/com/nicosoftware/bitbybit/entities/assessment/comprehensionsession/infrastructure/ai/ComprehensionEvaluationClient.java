package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.nicosoftware.bitbybit.common.exception.AiServiceUnavailableException;

@Service
public class ComprehensionEvaluationClient {

    private final RestTemplate restTemplate;
    private final String aiServerUrl;

    public ComprehensionEvaluationClient(@Value("${app.ai.server.url:http://localhost:8000}") String aiServerUrl) {
        this.aiServerUrl = aiServerUrl;
        this.restTemplate = new RestTemplate();
    }

    public ComprehensionAiResponse evaluate(Resource audioResource, String questionText, String expectedAnswer,
            String language) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("audio", audioResource);
            body.add("question_text", questionText != null ? questionText : "");
            body.add("expected_answer", expectedAnswer != null ? expectedAnswer : "");
            body.add("language", language != null ? language : "en");

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            return restTemplate.postForObject(
                    aiServerUrl + "/api/evaluate-comprehension",
                    requestEntity,
                    ComprehensionAiResponse.class);
        } catch (RestClientResponseException e) {
            String body = e.getResponseBodyAsString();
            System.err.println("=== FASTAPI ERROR BODY ===: " + body);
            throw new AiServiceUnavailableException(
                    "AI grading engine error " + e.getStatusCode() + ": " + body, e);
        } catch (RestClientException e) {
            throw new AiServiceUnavailableException(
                    "AI grading engine is currently offline or unreachable: " + e.getMessage(), e);
        }
    }
}
