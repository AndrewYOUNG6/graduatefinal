package com.stylelab.controller;

import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.service.LocalImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;

@RestController @RequestMapping("/api/worker")
public class WorkerController {
    private final BusinessMapper mapper; private final LocalImageStorageService storage;
    @Value("${stylelab.worker.token:stylelab-worker-dev}") private String expectedToken;
    public WorkerController(BusinessMapper mapper,LocalImageStorageService storage){this.mapper=mapper;this.storage=storage;}
    public record CompleteRequest(String workerId,String resultImageId){}
    public record FailRequest(String workerId,String errorCode,String errorMessage){}
    public record HeartbeatRequest(String workerId,int progress){}
    @PostMapping("/jobs/claim") public ApiResponse<?> claim(@RequestHeader("X-Worker-Token") String token,@RequestParam(defaultValue="autodl-worker") String workerId){check(token);for(int i=0;i<3;i++){String id=mapper.findWaitingTaskId();if(id==null)return ApiResponse.ok(null);if(mapper.claimTask(id,workerId,LocalDateTime.now().plusMinutes(5))>0)return ApiResponse.ok(mapper.findTaskForWorker(id));}return ApiResponse.ok(null);}
    @PostMapping("/jobs/{id}/heartbeat") public ApiResponse<?> heartbeat(@RequestHeader("X-Worker-Token") String token,@PathVariable String id,@RequestBody HeartbeatRequest r){check(token);return mapper.heartbeat(id,r.workerId(),Math.max(20,Math.min(95,r.progress())),LocalDateTime.now().plusMinutes(5))>0?ApiResponse.ok(null):ApiResponse.error(409,"任务租约无效");}
    @PostMapping("/jobs/{id}/complete") public ApiResponse<?> complete(@RequestHeader("X-Worker-Token") String token,@PathVariable String id,@RequestBody CompleteRequest r){check(token);return mapper.completeTask(id,r.workerId(),r.resultImageId())>0?ApiResponse.ok(null):ApiResponse.error(409,"任务状态无效");}
    @PostMapping("/jobs/{id}/fail") public ApiResponse<?> fail(@RequestHeader("X-Worker-Token") String token,@PathVariable String id,@RequestBody FailRequest r){check(token);return mapper.failTask(id,r.workerId(),r.errorCode(),r.errorMessage())>0?ApiResponse.ok(null):ApiResponse.error(409,"任务状态无效");}
    @PostMapping(value="/jobs/{id}/files",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ApiResponse<?> upload(@RequestHeader("X-Worker-Token") String token,@PathVariable String id,@RequestParam String workerId,@RequestPart("file") MultipartFile file) throws IOException {check(token);String ownerId=mapper.findActiveTaskOwner(id,workerId);if(ownerId==null)throw new SecurityException("任务租约无效，不能上传结果图");return ApiResponse.ok(storage.save(ownerId,"result",file));}
    @GetMapping("/files/{id}") public ResponseEntity<?> file(@RequestHeader("X-Worker-Token") String token,@PathVariable String id) throws IOException {check(token);var image=storage.loadForAdmin(id);if(image==null)return ResponseEntity.notFound().build();return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.resource());}
    private void check(String token){if(!expectedToken.equals(token))throw new SecurityException("Worker Token 无效");}
}
