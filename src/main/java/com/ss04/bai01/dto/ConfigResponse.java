package com.ss04.bai01.dto;

import java.time.LocalDateTime;

public class ConfigResponse {
    private String applicationName;
    private String activeProfile;
    private String llmProvider;
    private String activeModel;
    private String baseUrl;
    private LocalDateTime timestamp;
    private String status;

    public ConfigResponse() {
    }

    public ConfigResponse(String applicationName, String activeProfile, String llmProvider, String activeModel, String baseUrl, LocalDateTime timestamp, String status) {
        this.applicationName = applicationName;
        this.activeProfile = activeProfile;
        this.llmProvider = llmProvider;
        this.activeModel = activeModel;
        this.baseUrl = baseUrl;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getApplicationName() {
        return applicationName;
    }

    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }

    public String getActiveProfile() {
        return activeProfile;
    }

    public void setActiveProfile(String activeProfile) {
        this.activeProfile = activeProfile;
    }

    public String getLlmProvider() {
        return llmProvider;
    }

    public void setLlmProvider(String llmProvider) {
        this.llmProvider = llmProvider;
    }

    public String getActiveModel() {
        return activeModel;
    }

    public void setActiveModel(String activeModel) {
        this.activeModel = activeModel;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
