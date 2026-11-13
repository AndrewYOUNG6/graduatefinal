package com.stylelab.controller;
import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.AdminMapper;
import com.stylelab.service.LocalImageStorageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
    private final AdminMapper mapper;
    private final LocalImageStorageService storage;
    public AdminController(AdminMapper mapper, LocalImageStorageService storage) { this.mapper=mapper; this.storage=storage; }
    public record ReviewRequest(@NotBlank String decision,String reason) {}
    @GetMapping("/dashboard") public ApiResponse<?> dashboard() { long tasks=mapper.countTasks(); Map<String,Object> data=new LinkedHashMap<>(); data.put("workCount",mapper.countWorks()); data.put("pendingWorkCount",mapper.countPendingWorks()); data.put("taskCount",tasks); data.put("taskSuccessRate",tasks==0?0:Math.round(mapper.countSuccessfulTasks()*1000.0/tasks)/10.0); data.put("commentCount",mapper.countComments()); return ApiResponse.ok(data); }
    @GetMapping("/works") public ApiResponse<?> works(@RequestParam(required=false) String status) { return ApiResponse.ok(status==null||status.isBlank()?mapper.findWorks():mapper.findWorksByStatus(status)); }
    @GetMapping("/works/{id}") public ApiResponse<?> workDetail(@PathVariable String id) { var work=mapper.findWorkDetail(id); return work==null?ApiResponse.error(404,"作品不存在"):ApiResponse.ok(work); }
    @GetMapping("/works/{id}/image") public ResponseEntity<?> workImage(@PathVariable String id) throws IOException { var work=mapper.findWorkDetail(id); if(work==null||work.resultImageId()==null) return ResponseEntity.notFound().build(); var image=storage.loadForAdmin(work.resultImageId()); if(image==null) return ResponseEntity.notFound().build(); return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(CacheControl.noStore()).body(image.resource()); }
    @PostMapping("/works/{id}/review") public ApiResponse<?> review(@PathVariable String id,@Valid @RequestBody ReviewRequest request) { if(!List.of("approved","rejected","offline").contains(request.decision())) return ApiResponse.error(400,"不支持的审核决定"); var work=mapper.findWorkDetail(id); if(work==null) return ApiResponse.error(404,"作品不存在"); if(request.decision().equals("approved")&&work.resultImageId()==null&&(work.resultImage()==null||work.resultImage().isBlank())) return ApiResponse.error(400,"作品没有结果图片，不能通过审核"); String publication=request.decision().equals("approved")?"published":request.decision(); String reason=request.reason()==null?"":request.reason(); mapper.reviewWork(id,request.decision(),publication,reason); mapper.insertWorkReview(id,"admin",request.decision(),reason); mapper.insertAudit("WORK_"+request.decision().toUpperCase(),"work",id,reason); return ApiResponse.ok(mapper.findWorkDetail(id)); }
    @GetMapping("/tasks") public ApiResponse<?> tasks() { return ApiResponse.ok(mapper.findTasks()); }
    @GetMapping("/comments") public ApiResponse<?> comments() { return ApiResponse.ok(mapper.findComments()); }
    @DeleteMapping("/comments/{id}") public ApiResponse<?> deleteComment(@PathVariable String id) { int changed=mapper.deleteComment(id); if(changed>0) mapper.insertAudit("COMMENT_DELETE","comment",id,"管理员删除评论"); return changed>0?ApiResponse.ok(null):ApiResponse.error(404,"评论不存在"); }
    @GetMapping("/audit-logs") public ApiResponse<?> auditLogs() { return ApiResponse.ok(mapper.findAuditLogs()); }
}
