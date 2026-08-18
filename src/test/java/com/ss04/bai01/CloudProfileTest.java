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
@ActiveProfiles("cloud")
class CloudProfileTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCloudProfileConfig() throws Exception {
        mockMvc.perform(get("/api/v1/incident/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationName").value("ai-logistics-incident-reporter"))
                .andExpect(jsonPath("$.activeProfile").value("cloud"))
                .andExpect(jsonPath("$.llmProvider").value("OpenRouter (Cloud Aggregator)"))
                .andExpect(jsonPath("$.activeModel").value("google/gemini-2.5-flash"))
                .andExpect(jsonPath("$.baseUrl").value("https://openrouter.ai/api/v1"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
