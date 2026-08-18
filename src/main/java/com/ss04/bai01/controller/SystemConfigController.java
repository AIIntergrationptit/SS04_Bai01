package com.ss04.bai01.controller;

import com.ss04.bai01.dto.ConfigResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    private final Environment environment;

    @Value("${spring.application.name:ai-logistics-incident-reporter}")
    private String applicationName;

    @Value("${incident.llm.provider:Unknown Provider}")
    private String llmProvider;

    @Value("${incident.llm.model-name:Unknown Model}")
    private String activeModel;

    @Value("${incident.llm.base-url:N/A}")
    private String baseUrl;

    public SystemConfigController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/config")
    public ConfigResponse getSystemConfig() {
        String[] activeProfiles = environment.getActiveProfiles();
        String activeProfileStr = (activeProfiles.length > 0)
                ? String.join(", ", activeProfiles)
                : "default";

        return new ConfigResponse(
                applicationName,
                activeProfileStr,
                llmProvider,
                activeModel,
                baseUrl,
                LocalDateTime.now(),
                "SUCCESS"
        );
    }
}
