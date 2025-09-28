package com.shubhpreet.DTPhysTestApplication.OpenAI.DTO;

import lombok.Data;
import java.util.List;

@Data
public class StructuredReportDTO {

    private UserDetails userDetails;
    private DepressionScore depressionSeverity;
    private List<String> keyInsights;
    private CategoryBreakdown categoryBreakdown;
    private List<String> recommendations;
    private Urgency urgencyLevel;

    @Data
    public static class UserDetails {
        private int age;
        private String gender;
    }

    @Data
    public static class DepressionScore {
        private SeverityLevel severityLevel;
        private Integer score;
    }

    @Data
    public static class CategoryBreakdown {
        private Symptom emotionalSymptoms;
        private Symptom physicalSymptoms;
        private Symptom cognitiveSymptoms;
    }

    @Data
    public static class Symptom {
        private Integer score;
        private SeverityLevel severityLevel;
    }

    @Data
    public static class Urgency {
        private UrgencyColor color;
        private String explanation;
    }

    public enum SeverityLevel {
        Minimal,
        Mild,
        Moderate,
        Moderately_severe,
        Severe
    }

    public enum UrgencyColor {
        Green,
        Yellow,
        Red
    }
}
