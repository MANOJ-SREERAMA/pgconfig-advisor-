package com.pgadvisor.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RecommendationReport {
    private ServerProfile profile;
    private List<Recommendation> recommendations = new ArrayList<>();
    private List<ValidationResult> validations = new ArrayList<>();
    private List<String> notes = new ArrayList<>();

    public RecommendationReport() {
    }

    public RecommendationReport(ServerProfile profile) {
        this.profile = profile;
    }

    public ServerProfile getProfile() { return profile; }
    public void setProfile(ServerProfile profile) { this.profile = profile; }
    public List<Recommendation> getRecommendations() { return recommendations; }
    public void setRecommendations(List<Recommendation> recommendations) { this.recommendations = recommendations; }
    public List<ValidationResult> getValidations() { return validations; }
    public void setValidations(List<ValidationResult> validations) { this.validations = validations; }
    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }

    public RecommendationReport addRecommendation(Recommendation recommendation) {
        recommendations.add(recommendation);
        return this;
    }

    public RecommendationReport addValidation(ValidationResult validation) {
        validations.add(validation);
        return this;
    }

    public RecommendationReport addNote(String note) {
        notes.add(note);
        return this;
    }

    public Map<String, Recommendation> recommendationMap() {
        Map<String, Recommendation> map = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            map.put(recommendation.getParameter(), recommendation);
        }
        return map;
    }

    public void sort() {
        recommendations.sort(Comparator.comparing(Recommendation::getParameter));
        validations.sort(Comparator.comparing(ValidationResult::getParameter));
    }

    public CurrentPgConfig toCurrentConfig() {
        Map<String, String> settings = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            settings.put(recommendation.getParameter(), recommendation.getValue());
        }
        return new CurrentPgConfig(profile == null ? "15" : profile.getPostgresVersion(), settings);
    }
}
