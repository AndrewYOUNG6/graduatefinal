package com.stylelab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:stylelabtest;MODE=MySQL;DB_CLOSE_DELAY=-1", "stylelab.storage.local-root=./target/admin-uploads"})
@AutoConfigureMockMvc
class AdminApiTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test @Timeout(20) void loginAndReadDashboard() throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0)).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        String token = json.path("data").path("token").asText();
        mockMvc.perform(get("/api/admin/dashboard").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.workCount").value(2));
        mockMvc.perform(get("/api/admin/dashboard/full").header("X-Admin-Token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.summary.workCount").value(2))
            .andExpect(jsonPath("$.data.trends.length()").value(7))
            .andExpect(jsonPath("$.data.alerts[0].level").isNotEmpty())
            .andExpect(jsonPath("$.data.database.isH2").value(true))
            .andExpect(jsonPath("$.data.database.isTiDB").value(false));
        mockMvc.perform(get("/api/admin/works").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].title").isNotEmpty())
            .andExpect(jsonPath("$.data[0].reviewStatus").isNotEmpty());
        mockMvc.perform(get("/api/admin/works/demo-work-1").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("雨后的旧街"))
            .andExpect(jsonPath("$.data.description").exists());
        mockMvc.perform(get("/api/admin/works/demo-work-2/review-context").header("X-Admin-Token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.work.title").value("山色有无中"))
            .andExpect(jsonPath("$.data.comments[0].content").value("留白处理得很好。"))
            .andExpect(jsonPath("$.data.comments[0].status").value("visible"));
        mockMvc.perform(get("/api/admin/comments/demo-comment-1/review-context").header("X-Admin-Token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.comment.content").value("留白处理得很好。"))
            .andExpect(jsonPath("$.data.work.title").value("山色有无中"))
            .andExpect(jsonPath("$.data.threadComments[0].id").value("demo-comment-1"));
        mockMvc.perform(get("/api/admin/tasks").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].ownerName").isNotEmpty())
            .andExpect(jsonPath("$.data[0].progress").isNumber());
    }

    @Test void protectedEndpointRejectsAnonymousUser() throws Exception {
        mockMvc.perform(get("/api/admin/works")).andExpect(status().isUnauthorized());
    }

    @Test void adminCanUploadAndPreviewTemplateReferenceImage() throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(body).path("data").path("token").asText();
        String response = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/api/admin/templates/oil/reference-image")
                .file(png()).header("X-Admin-Token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value("oil"))
            .andExpect(jsonPath("$.data.referenceImageId").isNotEmpty())
            .andReturn().getResponse().getContentAsString();
        String imageId = objectMapper.readTree(response).path("data").path("referenceImageId").asText();
        mockMvc.perform(get("/api/admin/templates/oil/reference-image").header("X-Admin-Token", token))
            .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        org.junit.jupiter.api.Assertions.assertFalse(imageId.isBlank());
    }

    private MockMultipartFile png() throws Exception {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return new MockMultipartFile("file", "reference.png", "image/png", output.toByteArray());
    }
}
