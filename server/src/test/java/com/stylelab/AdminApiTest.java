package com.stylelab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:stylelabtest;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AdminApiTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test void loginAndReadDashboard() throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0)).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        String token = json.path("data").path("token").asText();
        mockMvc.perform(get("/api/admin/dashboard").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.workCount").value(2));
        mockMvc.perform(get("/api/admin/works").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].title").isNotEmpty())
            .andExpect(jsonPath("$.data[0].reviewStatus").isNotEmpty());
        mockMvc.perform(get("/api/admin/works/demo-work-1").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("雨后的旧街"))
            .andExpect(jsonPath("$.data.description").exists());
        mockMvc.perform(get("/api/admin/tasks").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].ownerName").isNotEmpty())
            .andExpect(jsonPath("$.data[0].progress").isNumber());
    }

    @Test void protectedEndpointRejectsAnonymousUser() throws Exception {
        mockMvc.perform(get("/api/admin/works")).andExpect(status().isUnauthorized());
    }
}
