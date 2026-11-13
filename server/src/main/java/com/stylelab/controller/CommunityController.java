package com.stylelab.controller;

import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.BusinessMapper;
import com.stylelab.service.LocalImageStorageService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.*;

@RestController @RequestMapping("/api/public/works")
public class CommunityController {
    private final BusinessMapper mapper; private final LocalImageStorageService storage;
    public CommunityController(BusinessMapper mapper,LocalImageStorageService storage){this.mapper=mapper;this.storage=storage;}
    @GetMapping public ApiResponse<?> list(@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="all") String templateId,@RequestParam(defaultValue="latest") String sort,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="6") int pageSize){var all=mapper.findPublicWorks(keyword,templateId,sort);int from=Math.min(Math.max(0,(page-1)*pageSize),all.size()),to=Math.min(from+Math.max(1,pageSize),all.size());Map<String,Object> out=new LinkedHashMap<>();out.put("items",all.subList(from,to));out.put("total",all.size());out.put("page",page);out.put("pageSize",pageSize);out.put("hasMore",to<all.size());return ApiResponse.ok(out);}
    @GetMapping("/{id}") public ApiResponse<?> detail(@PathVariable String id){var row=mapper.findAccessibleWork(id,"-");if(row==null)return ApiResponse.error(404,"作品不存在");mapper.incrementView(id);return ApiResponse.ok(mapper.findAccessibleWork(id,"-"));}
    @GetMapping("/{id}/comments") public ApiResponse<?> comments(@PathVariable String id){return ApiResponse.ok(mapper.findComments(id));}
    @GetMapping("/{id}/image") public ResponseEntity<?> image(@PathVariable String id) throws IOException {var work=mapper.findAccessibleWork(id,"-");if(work==null||work.resultImageId()==null)return ResponseEntity.notFound().build();var image=storage.loadForAdmin(work.resultImageId());if(image==null)return ResponseEntity.notFound().build();return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(CacheControl.noCache()).body(image.resource());}
}
