package com.stylelab.controller;

import com.stylelab.auth.UserContext;
import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.mapper.UserMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/tasks")
public class TaskController {
    private final BusinessMapper mapper; private final UserMapper users;
    public TaskController(BusinessMapper mapper,UserMapper users){this.mapper=mapper;this.users=users;}
    public record CreateRequest(@NotBlank String clientRequestId,@NotBlank String mode,String templateId,String templateName,@NotBlank String strength,@NotBlank String contentImageId,String styleImageId,String paramSnapshot){}
    @PostMapping public ApiResponse<?> create(@Valid @RequestBody CreateRequest r){String userId=UserContext.requireUserId();String existing=mapper.findTaskIdByRequest(userId,r.clientRequestId());if(existing!=null)return ApiResponse.ok(mapper.findTask(existing,userId));if(!r.mode().equals("template")&&!r.mode().equals("custom"))return ApiResponse.error(400,"创作方式无效");if(mapper.countOwnedImage(r.contentImageId(),userId,"content")==0)return ApiResponse.error(400,"内容图片不存在或不属于当前用户");if(r.mode().equals("custom")&&(r.styleImageId()==null||mapper.countOwnedImage(r.styleImageId(),userId,"style")==0))return ApiResponse.error(400,"自定义风格必须上传自己的风格图");var user=users.findById(userId);String id="task-"+UUID.randomUUID();mapper.insertTask(id,r.clientRequestId(),userId,user.nickname(),r.mode(),r.templateId(),r.templateName(),r.strength(),r.contentImageId(),r.mode().equals("custom")?r.styleImageId():null,r.paramSnapshot()==null?"{}":r.paramSnapshot());return ApiResponse.ok(mapper.findTask(id,userId));}
    @GetMapping public ApiResponse<?> list(){return ApiResponse.ok(mapper.findTasks(UserContext.requireUserId()));}
    @GetMapping("/{id}") public ApiResponse<?> detail(@PathVariable String id){var row=mapper.findTask(id,UserContext.requireUserId());return row==null?ApiResponse.error(404,"任务不存在"):ApiResponse.ok(row);}
    @PostMapping("/{id}/retry") public ApiResponse<?> retry(@PathVariable String id){String uid=UserContext.requireUserId();var old=mapper.findTask(id,uid);if(old==null||!old.status().equals("failed"))return ApiResponse.error(400,"只有失败任务可以重试");var user=users.findById(uid);String next="task-"+UUID.randomUUID();mapper.insertTask(next,"retry-"+UUID.randomUUID(),uid,user.nickname(),old.mode(),old.templateId(),old.templateName(),old.strength(),old.contentImageId(),old.styleImageId(),"{}");mapper.setRetryOf(next,uid,id);return ApiResponse.ok(mapper.findTask(next,uid));}
    @PostMapping("/{id}/favorite") public ApiResponse<?> favorite(@PathVariable String id){String uid=UserContext.requireUserId();if(mapper.toggleFavorite(id,uid)==0)return ApiResponse.error(404,"任务不存在");return ApiResponse.ok(mapper.findTask(id,uid));}
    @DeleteMapping("/{id}") public ApiResponse<?> delete(@PathVariable String id){return mapper.deleteTask(id,UserContext.requireUserId())>0?ApiResponse.ok(null):ApiResponse.error(404,"任务不存在");}
}
