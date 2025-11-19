package com.example.crisismap.client;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MockMlClient {

    public Map<String,Object> predictUrgency(String text) {
        String lower = (text == null) ? "" : text.toLowerCase();
        if (lower.contains("stuck") || lower.contains("need") || lower.contains("help needed") || lower.contains("trapped")) {
            return Map.of("label","URGENT","score",0.95);
        }
        if (lower.contains("flood")) return Map.of("label","MODERATE","score",0.7);
        return Map.of("label","NOT_RELEVANT","score",0.2);
    }


    public String extractLocation(String text) {
        String lower = text.toLowerCase();
        if(lower.contains("bandra")) return "Bandra, Mumbai";
        if(lower.contains("indore")) return "Indore, MP";
        return null;
    }
}
