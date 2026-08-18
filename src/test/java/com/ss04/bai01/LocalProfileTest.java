package com.ss04.bai01;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class LocalProfileTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testLocalProfileConfig() throws Exception {
        mockMvc.perform(get("/api/v1/incident/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationName").value("ai-logistics-incident-reporter"))
                .andExpect(jsonPath("$.activeProfile").value("local"))
                .andExpect(jsonPath("$.llmProvider").value("Ollama (Local)"))
                .andExpect(jsonPath("$.activeModel").value("qwen2.5-coder:7b"))
                .andExpect(jsonPath("$.baseUrl").value("http://localhost:11434"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
