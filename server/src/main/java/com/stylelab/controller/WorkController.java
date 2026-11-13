package com.stylelab.controller;

import com.stylelab.auth.UserContext;
import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.mapper.UserMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/works")
public class WorkController {
    private final BusinessMapper mapper; private final UserMapper users;
    public WorkController(BusinessMapper mapper,UserMapper users){this.mapper=mapper;this.users=users;}
    public record PublishRequest(@NotBlank String taskId,@NotBlank String title,String description){}
    public record CommentRequest(@NotBlank String content){}
    @PostMapping public ApiResponse<?> publish(@Valid @RequestBody PublishRequest r){String uid=UserContext.requireUserId();var user=users.findById(uid);String id="work-"+UUID.randomUUID();int n=mapper.insertWork(id,r.taskId(),uid,clean(r.title(),100),clean(r.description(),500),user.nickname());if(n==0)return ApiResponse.error(400,"任务未完成、已发布或无权操作");return ApiResponse.ok(mapper.findAccessibleWork(id,uid));}
    @GetMapping("/mine") public ApiResponse<?> mine(){return ApiResponse.ok(mapper.findMyWorks(UserContext.requireUserId()));}
    @GetMapping("/{id}") public ApiResponse<?> detail(@PathVariable String id){var row=mapper.findAccessibleWork(id,UserContext.requireUserId());return row==null?ApiResponse.error(404,"作品不存在"):ApiResponse.ok(row);}
    @PostMapping("/{id}/withdraw") public ApiResponse<?> withdraw(@PathVariable String id){String uid=UserContext.requireUserId();return mapper.withdrawWork(id,uid)>0?ApiResponse.ok(mapper.findAccessibleWork(id,uid)):ApiResponse.error(400,"当前状态不能撤回");}
    @PostMapping("/{id}/resubmit") public ApiResponse<?> resubmit(@PathVariable String id){String uid=UserContext.requireUserId();return mapper.resubmitWork(id,uid)>0?ApiResponse.ok(mapper.findAccessibleWork(id,uid)):ApiResponse.error(400,"当前状态不能重新提交");}
    @DeleteMapping("/{id}") public ApiResponse<?> delete(@PathVariable String id){return mapper.deleteWork(id,UserContext.requireUserId())>0?ApiResponse.ok(null):ApiResponse.error(404,"作品不存在");}
    @PostMapping("/{id}/like") public ApiResponse<?> like(@PathVariable String id){String uid=UserContext.requireUserId();if(mapper.hasLike(id,uid)>0)mapper.removeLike(id,uid);else mapper.addLike(id,uid);mapper.refreshLikeCount(id);return ApiResponse.ok(mapper.findAccessibleWork(id,uid));}
    @PostMapping("/{id}/comments") public ApiResponse<?> comment(@PathVariable String id,@Valid @RequestBody CommentRequest r){String uid=UserContext.requireUserId();var user=users.findById(uid);String cid="comment-"+UUID.randomUUID();if(mapper.insertComment(cid,id,uid,user.nickname(),clean(r.content(),200))==0)return ApiResponse.error(404,"作品不可评论");return ApiResponse.ok(mapper.findComments(id));}
    @DeleteMapping("/comments/{id}") public ApiResponse<?> deleteComment(@PathVariable String id){return mapper.deleteOwnComment(id,UserContext.requireUserId())>0?ApiResponse.ok(null):ApiResponse.error(404,"评论不存在或无权删除");}
    private String clean(String value,int max){String v=value==null?"":value.trim();return v.substring(0,Math.min(v.length(),max));}
}
