package com.stylelab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:coreapitest;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "stylelab.storage.local-root=./target/test-uploads"
})
@AutoConfigureMockMvc
class CoreApiTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test void loginReturnsStableUserAndToken() throws Exception {
        JsonNode first = login("stable-development-code");
        JsonNode second = login("stable-development-code");
        org.junit.jupiter.api.Assertions.assertEquals(first.at("/data/user/id").asText(), second.at("/data/user/id").asText());
        mockMvc.perform(get("/api/v1/users/me").header("Authorization", "Bearer " + first.at("/data/accessToken").asText()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.nickname").value("测试用户"));
    }

    @Test void templatesArePublicButUploadRequiresLogin() throws Exception {
        String adminBody = mockMvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken = objectMapper.readTree(adminBody).path("data").path("token").asText();
        String uploadBody = mockMvc.perform(multipart("/api/admin/templates/oil/reference-image").file(png()).header("X-Admin-Token", adminToken))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String referenceId = objectMapper.readTree(uploadBody).path("data").path("referenceImageId").asText();
        var template = objectMapper.createObjectNode().put("id", "oil").put("name", "经典油画").put("category", "经典艺术")
            .put("description", "厚重笔触").put("coverUrl", "/assets/oil-cover.png").put("exampleUrl", "/assets/oil-example.png")
            .put("referenceImageId", referenceId).put("version", "1.0").put("enabled", true)
            .put("configJson", "{\"weak\":{\"queryPreserve\":0.8,\"attentionTemperature\":1.2},\"medium\":{\"queryPreserve\":0.6,\"attentionTemperature\":1.0},\"strong\":{\"queryPreserve\":0.4,\"attentionTemperature\":0.8}}");
        mockMvc.perform(put("/api/admin/templates/oil").header("X-Admin-Token", adminToken).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(template)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.enabled").value(true));
        String publicTemplates = mockMvc.perform(get("/api/v1/templates")).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1)).andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(publicTemplates.contains("referenceImageId"));
        org.junit.jupiter.api.Assertions.assertFalse(publicTemplates.contains("configJson"));
        MockMultipartFile file = png();
        mockMvc.perform(multipart("/api/v1/files/images").file(file).param("resourceType", "content"))
            .andExpect(status().isUnauthorized());
    }

    @Test void loggedInUserCanUploadAndReadOwnImage() throws Exception {
        String token = login("uploader-code").at("/data/accessToken").asText();
        String body = mockMvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType", "content").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.width").value(256)).andReturn().getResponse().getContentAsString();
        String id = objectMapper.readTree(body).at("/data/id").asText();
        mockMvc.perform(get("/api/v1/files/" + id).header("Authorization", "Bearer " + token))
            .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    private JsonNode login(String code) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/wechat-login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"" + code + "\",\"nickname\":\"测试用户\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0)).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    private MockMultipartFile png() throws Exception {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return new MockMultipartFile("file", "test.png", "image/png", output.toByteArray());
    }
}
