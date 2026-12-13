package com.stylelab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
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
    @Test @Timeout(30) void completePublishReviewCommunityFlow() throws Exception {
        String adminLogin=mvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String setupAdminToken=json.readTree(adminLogin).at("/data/token").asText(); configureOilTemplate(setupAdminToken);
        String login=mvc.perform(post("/api/v1/auth/wechat-login").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"flow-user\",\"nickname\":\"链路用户\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token=json.readTree(login).at("/data/accessToken").asText();
        String upload=mvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType","content").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String imageId=json.readTree(upload).at("/data/id").asText();
        String create=mvc.perform(post("/api/v1/tasks").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"clientRequestId\":\"flow-1\",\"mode\":\"template\",\"templateId\":\"oil\",\"templateName\":\"经典油画\",\"strength\":\"medium\",\"contentImageId\":\""+imageId+"\"}" )).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("waiting")).andReturn().getResponse().getContentAsString();
        String taskId=json.readTree(create).at("/data/id").asText();
        mvc.perform(post("/api/worker/jobs/claim?workerId=test-worker").header("X-Worker-Token","stylelab-worker-dev"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(taskId))
                .andExpect(jsonPath("$.data.paramSnapshot.contractVersion").value("1.0"))
                .andExpect(jsonPath("$.data.paramSnapshot.modelVersion").value("StyleID-d4ea655-sd-v1-4"))
                .andExpect(jsonPath("$.data.paramSnapshot.configVersion").value("1.0"))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.gamma").value(0.6))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.temperature").value(1.0))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.ddimInvSteps").value(50));
        String resultUpload=mvc.perform(multipart("/api/worker/jobs/"+taskId+"/files").file(png()).param("workerId","test-worker").header("X-Worker-Token","stylelab-worker-dev")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String resultImageId=json.readTree(resultUpload).at("/data/id").asText();
        mvc.perform(post("/api/worker/jobs/"+taskId+"/complete").header("X-Worker-Token","stylelab-worker-dev").contentType(MediaType.APPLICATION_JSON).content("{\"workerId\":\"test-worker\",\"resultImageId\":\""+resultImageId+"\"}" )).andExpect(status().isOk());
        mvc.perform(get("/api/v1/files/"+resultImageId).header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(get("/api/v1/tasks/"+taskId+"/original-image").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        String edited=mvc.perform(multipart("/api/v1/tasks/"+taskId+"/edited-images").file(png()).param("sourceImageId",resultImageId).param("editSnapshot","{\"cropRatio\":\"1:1\",\"rotation\":90,\"flipHorizontal\":false,\"scale\":1.2,\"outputWidth\":512,\"outputHeight\":512}").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String editedImageId=json.readTree(edited).at("/data/resultImageId").asText();
        org.junit.jupiter.api.Assertions.assertNotEquals(resultImageId,editedImageId);
        String publish=mvc.perform(post("/api/v1/works").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"taskId\":\""+taskId+"\",\"title\":\"闭环作品\",\"description\":\"审核测试\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String workId=json.readTree(publish).at("/data/id").asText();
        mvc.perform(post("/api/v1/tasks/"+taskId+"/restore-original").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.data.resultImageId").value(resultImageId));
        mvc.perform(get("/api/v1/works/"+workId).header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.data.resultImageId").value(editedImageId));
        String admin=mvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}" )).andReturn().getResponse().getContentAsString();
        String adminToken=json.readTree(admin).at("/data/token").asText();
        mvc.perform(post("/api/admin/works/"+workId+"/review").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"approved\",\"reason\":\"\"}" )).andExpect(status().isOk());
        mvc.perform(get("/api/public/works/"+workId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("闭环作品"));
        String commentResponse=mvc.perform(post("/api/v1/works/"+workId+"/comments").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"完整链路评论 🎨✨\"}" )).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].content").value("完整链路评论 🎨✨")).andReturn().getResponse().getContentAsString();
        String commentId=json.readTree(commentResponse).at("/data/0/id").asText();
        mvc.perform(post("/api/v1/works/"+workId+"/like").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.data.likes").value(1));
        mvc.perform(get("/api/public/works?keyword=闭环&page=1&pageSize=6").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1)).andExpect(jsonPath("$.data.items[0].commentCount").value(1)).andExpect(jsonPath("$.data.items[0].liked").value(true));
        mvc.perform(get("/api/public/works/"+workId+"/image")).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(post("/api/admin/comments/"+commentId+"/moderate").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"hidden\",\"reason\":\"测试隐藏\"}" )).andExpect(status().isOk());
        mvc.perform(get("/api/public/works/"+workId+"/comments")).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(post("/api/admin/comments/"+commentId+"/moderate").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"visible\",\"reason\":\"复核恢复\"}" )).andExpect(status().isOk());
        mvc.perform(post("/api/admin/works/"+workId+"/review").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"offline\",\"reason\":\"复核\"}" )).andExpect(status().isOk()).andExpect(jsonPath("$.data.reviewStatus").value("offline"));
        mvc.perform(get("/api/public/works/"+workId)).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(404));
        mvc.perform(post("/api/admin/works/"+workId+"/review").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"restore\",\"reason\":\"复核通过\"}" )).andExpect(status().isOk()).andExpect(jsonPath("$.data.reviewStatus").value("approved"));
    }
    @Test @Timeout(30) void customTaskProvidesCanonicalWorkerSnapshot() throws Exception {
        String login=mvc.perform(post("/api/v1/auth/wechat-login").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"custom-worker-user\",\"nickname\":\"自定义用户\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token=json.readTree(login).at("/data/accessToken").asText();
        String contentUpload=mvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType","content").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String styleUpload=mvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType","style").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String contentId=json.readTree(contentUpload).at("/data/id").asText();
        String styleId=json.readTree(styleUpload).at("/data/id").asText();
        String create=mvc.perform(post("/api/v1/tasks").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"clientRequestId\":\"custom-worker-1\",\"mode\":\"custom\",\"strength\":\"medium\",\"contentImageId\":\""+contentId+"\",\"styleImageId\":\""+styleId+"\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String taskId=json.readTree(create).at("/data/id").asText();
        mvc.perform(post("/api/worker/jobs/claim?workerId=custom-worker").header("X-Worker-Token","stylelab-worker-dev"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(taskId))
                .andExpect(jsonPath("$.data.paramSnapshot.contractVersion").value("1.0"))
                .andExpect(jsonPath("$.data.paramSnapshot.configVersion").value("custom-1.0"))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.gamma").value(0.75))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.temperature").value(1.5))
                .andExpect(jsonPath("$.data.paramSnapshot.parameters.ddimInvSteps").value(50));
    }
    @Test @Timeout(30) void templateTaskCarriesUploadedReferenceImageSnapshot() throws Exception {
        String adminLogin=mvc.perform(post("/api/admin/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"stylelab123\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken=json.readTree(adminLogin).at("/data/token").asText();
        String referenceId=configureOilTemplate(adminToken);
        String login=mvc.perform(post("/api/v1/auth/wechat-login").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"reference-task-user\",\"nickname\":\"参考图用户\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token=json.readTree(login).at("/data/accessToken").asText();
        String upload=mvc.perform(multipart("/api/v1/files/images").file(png()).param("resourceType","content").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String contentId=json.readTree(upload).at("/data/id").asText();
        String create=mvc.perform(post("/api/v1/tasks").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{\"clientRequestId\":\"reference-task-1\",\"mode\":\"template\",\"templateId\":\"oil\",\"strength\":\"medium\",\"contentImageId\":\""+contentId+"\"}" )).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String taskId=json.readTree(create).at("/data/id").asText();
        mvc.perform(post("/api/worker/jobs/claim?workerId=reference-worker").header("X-Worker-Token","stylelab-worker-dev"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(taskId)).andExpect(jsonPath("$.data.paramSnapshot.templateReferenceImageId").value(referenceId));
    }
    private String configureOilTemplate(String adminToken) throws Exception {
        String reference=mvc.perform(multipart("/api/admin/templates/oil/reference-image").file(png()).header("X-Admin-Token",adminToken)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String referenceId=json.readTree(reference).at("/data/referenceImageId").asText();
        var template=json.createObjectNode().put("id","oil").put("name","经典油画").put("category","经典艺术").put("description","厚重笔触")
            .put("coverUrl","/assets/oil-cover.png").put("exampleUrl","/assets/oil-example.png").put("referenceImageId",referenceId).put("version","1.0").put("enabled",true)
            .put("configJson","{\"weak\":{\"queryPreserve\":0.8,\"attentionTemperature\":1.2},\"medium\":{\"queryPreserve\":0.6,\"attentionTemperature\":1.0},\"strong\":{\"queryPreserve\":0.4,\"attentionTemperature\":0.8}}");
        mvc.perform(put("/api/admin/templates/oil").header("X-Admin-Token",adminToken).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(template)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.enabled").value(true));
        return referenceId;
    }
    private MockMultipartFile png() throws Exception {BufferedImage image=new BufferedImage(256,256,BufferedImage.TYPE_INT_RGB);ByteArrayOutputStream output=new ByteArrayOutputStream();ImageIO.write(image,"png",output);return new MockMultipartFile("file","flow.png","image/png",output.toByteArray());}
}
