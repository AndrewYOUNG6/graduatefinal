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

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:businessflow;MODE=MySQL;DB_CLOSE_DELAY=-1","stylelab.storage.local-root=./target/flow-uploads","stylelab.worker.mock-enabled=false"})
@AutoConfigureMockMvc
class BusinessFlowTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper json;
    @Test void completePublishReviewCommunityFlow() throws Exception {
        String login=mvc.perform(post("/api/v1/auth/wechat-login").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"flow-user\",\"nickname\":\"链路用户\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token=json.readTree(login).at("/data/accessToken").asText();
        String upload=mvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType","content").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String imageId=json.readTree(upload).at("/data/id").asText();
        String create=mvc.perform(post("/api/v1/tasks").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"clientRequestId\":\"flow-1\",\"mode\":\"template\",\"templateId\":\"oil\",\"templateName\":\"经典油画\",\"strength\":\"medium\",\"contentImageId\":\""+imageId+"\"}" )).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("waiting")).andReturn().getResponse().getContentAsString();
        String taskId=json.readTree(create).at("/data/id").asText();
        mvc.perform(post("/api/worker/jobs/claim?workerId=test-worker").header("X-Worker-Token","stylelab-worker-dev")).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(taskId));
        mvc.perform(post("/api/worker/jobs/"+taskId+"/complete").header("X-Worker-Token","stylelab-worker-dev").contentType(MediaType.APPLICATION_JSON).content("{\"workerId\":\"test-worker\",\"resultImageId\":\""+imageId+"\"}" )).andExpect(status().isOk());
        String publish=mvc.perform(post("/api/v1/works").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"taskId\":\""+taskId+"\",\"title\":\"闭环作品\",\"description\":\"审核测试\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String workId=json.readTree(publish).at("/data/id").asText();
        String admin=mvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}" )).andReturn().getResponse().getContentAsString();
        String adminToken=json.readTree(admin).at("/data/token").asText();
        mvc.perform(post("/api/admin/works/"+workId+"/review").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"approved\",\"reason\":\"\"}" )).andExpect(status().isOk());
        mvc.perform(get("/api/public/works/"+workId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("闭环作品"));
        mvc.perform(post("/api/v1/works/"+workId+"/comments").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"完整链路评论\"}" )).andExpect(status().isOk());
        mvc.perform(post("/api/v1/works/"+workId+"/like").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.data.likes").value(1));
        mvc.perform(get("/api/public/works/"+workId+"/image")).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
    }
    private MockMultipartFile png() throws Exception {BufferedImage image=new BufferedImage(256,256,BufferedImage.TYPE_INT_RGB);ByteArrayOutputStream output=new ByteArrayOutputStream();ImageIO.write(image,"png",output);return new MockMultipartFile("file","flow.png","image/png",output.toByteArray());}
}
