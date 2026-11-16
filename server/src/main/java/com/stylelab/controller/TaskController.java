package com.stylelab.controller;

import com.stylelab.auth.UserContext;
import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.mapper.UserMapper;
import com.stylelab.mapper.TemplateMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.stylelab.service.LocalImageStorageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/tasks")
public class TaskController {
    private final BusinessMapper mapper; private final UserMapper users; private final TemplateMapper templates; private final ObjectMapper json; private final LocalImageStorageService storage;
    public TaskController(BusinessMapper mapper,UserMapper users,TemplateMapper templates,ObjectMapper json,LocalImageStorageService storage){this.mapper=mapper;this.users=users;this.templates=templates;this.json=json;this.storage=storage;}
    public record CreateRequest(@NotBlank String clientRequestId,@NotBlank String mode,String templateId,String templateName,@NotBlank String strength,@NotBlank String contentImageId,String styleImageId,String paramSnapshot){}
    @PostMapping public ApiResponse<?> create(@Valid @RequestBody CreateRequest r){String userId=UserContext.requireUserId();String existing=mapper.findTaskIdByRequest(userId,r.clientRequestId());if(existing!=null)return ApiResponse.ok(mapper.findTask(existing,userId));if(!r.mode().equals("template")&&!r.mode().equals("custom"))return ApiResponse.error(400,"创作方式无效");if(!java.util.Set.of("weak","medium","strong").contains(r.strength()))return ApiResponse.error(400,"风格强度无效");if(mapper.countOwnedImage(r.contentImageId(),userId,"content")==0)return ApiResponse.error(400,"内容图片不存在或不属于当前用户");if(r.mode().equals("custom")&&(r.styleImageId()==null||mapper.countOwnedImage(r.styleImageId(),userId,"style")==0))return ApiResponse.error(400,"自定义风格必须上传自己的风格图");String templateId=null,templateName="自定义风格",snapshot;if(r.mode().equals("template")){var template=templates.findEnabledById(r.templateId());if(template==null)return ApiResponse.error(400,"模板不存在、未启用或配置不完整");templateId=template.id();templateName=template.name();snapshot=templateSnapshot(template,r.strength());}else{snapshot=customSnapshot(r.strength());}var user=users.findById(userId);String id="task-"+UUID.randomUUID();mapper.insertTask(id,r.clientRequestId(),userId,user.nickname(),r.mode(),templateId,templateName,r.strength(),r.contentImageId(),r.mode().equals("custom")?r.styleImageId():null,snapshot);return ApiResponse.ok(mapper.findTask(id,userId));}
    @GetMapping public ApiResponse<?> list(){return ApiResponse.ok(mapper.findTasks(UserContext.requireUserId()));}
    @GetMapping("/{id}") public ApiResponse<?> detail(@PathVariable String id){var row=mapper.findTask(id,UserContext.requireUserId());return row==null?ApiResponse.error(404,"任务不存在"):ApiResponse.ok(row);}
    @PostMapping("/{id}/retry") public ApiResponse<?> retry(@PathVariable String id){String uid=UserContext.requireUserId();String next="task-"+UUID.randomUUID();if(mapper.insertRetryTask(next,"retry-"+UUID.randomUUID(),id,uid)==0)return ApiResponse.error(400,"只有自己的失败任务可以重试");return ApiResponse.ok(mapper.findTask(next,uid));}
    @PostMapping("/{id}/favorite") public ApiResponse<?> favorite(@PathVariable String id){String uid=UserContext.requireUserId();if(mapper.toggleFavorite(id,uid)==0)return ApiResponse.error(404,"任务不存在");return ApiResponse.ok(mapper.findTask(id,uid));}
    @DeleteMapping("/{id}") public ApiResponse<?> delete(@PathVariable String id){return mapper.deleteTask(id,UserContext.requireUserId())>0?ApiResponse.ok(null):ApiResponse.error(404,"任务不存在");}
    @Transactional @PostMapping(value="/{id}/edited-images",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<?> saveEditedImage(@PathVariable String id,@RequestParam String sourceImageId,@RequestParam String editSnapshot,@RequestPart("file") MultipartFile file) throws IOException {String uid=UserContext.requireUserId();if(mapper.countEditableImage(id,uid,sourceImageId)==0)return ApiResponse.error(400,"源图片不属于该任务或任务尚未完成");validateEditSnapshot(editSnapshot);var saved=storage.save(uid,"edited_result",file);String outputId=String.valueOf(saved.get("id"));mapper.insertImageEdit("edit-"+UUID.randomUUID(),id,uid,sourceImageId,outputId,editSnapshot);if(mapper.selectTaskImage(id,uid,outputId)==0)throw new IllegalStateException("保存编辑结果失败");return ApiResponse.ok(mapper.findTask(id,uid));}
    @PostMapping("/{id}/restore-original") public ApiResponse<?> restoreOriginal(@PathVariable String id){String uid=UserContext.requireUserId();return mapper.restoreOriginalImage(id,uid)>0?ApiResponse.ok(mapper.findTask(id,uid)):ApiResponse.error(400,"任务尚未完成");}
    @GetMapping("/{id}/original-image") public ResponseEntity<?> originalImage(@PathVariable String id) throws IOException {String uid=UserContext.requireUserId();String imageId=mapper.findOriginalResultImage(id,uid);if(imageId==null)return ResponseEntity.notFound().build();var image=storage.loadOwned(uid,imageId);return image==null?ResponseEntity.notFound().build():ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(CacheControl.noStore()).body(image.resource());}
    private String templateSnapshot(com.stylelab.model.TemplateRecord template,String strength){try{var root=json.createObjectNode();root.put("mode","template");root.put("templateId",template.id());root.put("templateName",template.name());root.put("templateVersion",template.version());root.put("modelVersion","StyleID-0.1");root.put("strength",strength);var config=json.readTree(template.configJson()==null?"{}":template.configJson());root.set("parameters",config.path(strength));return json.writeValueAsString(root);}catch(Exception e){throw new IllegalArgumentException("模板参数配置无效");}}
    private String customSnapshot(String strength){try{ObjectNode root=json.createObjectNode();root.put("mode","custom");root.put("modelVersion","StyleID-0.1");root.put("configVersion","custom-1.0");root.put("strength",strength);return json.writeValueAsString(root);}catch(Exception e){throw new IllegalStateException(e);}}
    private void validateEditSnapshot(String value){try{var node=json.readTree(value);int rotation=node.path("rotation").asInt(-1);double scale=node.path("scale").asDouble(0);String ratio=node.path("cropRatio").asText("");if(!java.util.Set.of(0,90,180,270).contains(rotation))throw new IllegalArgumentException("旋转角度无效");if(scale<0.5||scale>5)throw new IllegalArgumentException("缩放比例无效");if(!java.util.Set.of("free","1:1","4:3","3:4","16:9").contains(ratio))throw new IllegalArgumentException("裁剪比例无效");if(node.path("outputWidth").asInt(0)<256||node.path("outputHeight").asInt(0)<256)throw new IllegalArgumentException("输出图片分辨率过低");}catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("编辑参数格式无效");}}
}
