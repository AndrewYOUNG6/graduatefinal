package com.stylelab.controller;

import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.service.LocalImageStorageService;
import com.stylelab.auth.UserSessionService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.*;

@RestController @RequestMapping("/api/public/works")
public class CommunityController {
    private final BusinessMapper mapper; private final LocalImageStorageService storage; private final UserSessionService sessions;
    public CommunityController(BusinessMapper mapper,LocalImageStorageService storage,UserSessionService sessions){this.mapper=mapper;this.storage=storage;this.sessions=sessions;}
    @GetMapping public ApiResponse<?> list(@RequestHeader(value="Authorization",required=false) String authorization,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="all") String templateId,@RequestParam(defaultValue="latest") String sort,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="6") int pageSize){page=Math.max(1,page);pageSize=Math.max(1,Math.min(30,pageSize));if(!List.of("latest","hot").contains(sort))sort="latest";String viewer=viewer(authorization);long total=mapper.countPublicWorks(keyword.trim(),templateId);var items=mapper.findPublicWorks(keyword.trim(),templateId,sort,viewer,pageSize,(page-1)*pageSize);Map<String,Object> out=new LinkedHashMap<>();out.put("items",items);out.put("total",total);out.put("page",page);out.put("pageSize",pageSize);out.put("hasMore",(long)page*pageSize<total);return ApiResponse.ok(out);}
    @GetMapping("/{id}") public ApiResponse<?> detail(@RequestHeader(value="Authorization",required=false) String authorization,@PathVariable String id){String viewer=viewer(authorization);var row=mapper.findAccessibleWork(id,"-",viewer);if(row==null)return ApiResponse.error(404,"作品不存在");mapper.incrementView(id);return ApiResponse.ok(mapper.findAccessibleWork(id,"-",viewer));}
    @GetMapping("/{id}/comments") public ApiResponse<?> comments(@PathVariable String id){return mapper.countPublicWork(id)>0?ApiResponse.ok(mapper.findComments(id)):ApiResponse.error(404,"作品不存在或已下架");}
    @GetMapping("/{id}/image") public ResponseEntity<?> image(@PathVariable String id) throws IOException {var work=mapper.findAccessibleWork(id,"-","");if(work==null||work.resultImageId()==null)return ResponseEntity.notFound().build();var image=storage.loadForAdmin(work.resultImageId());if(image==null)return ResponseEntity.notFound().build();return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(CacheControl.noCache()).body(image.resource());}
    private String viewer(String authorization){if(authorization==null||!authorization.startsWith("Bearer "))return "";String user=sessions.resolve(authorization.substring(7));return user==null?"":user;}
}
