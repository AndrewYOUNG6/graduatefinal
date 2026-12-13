package com.stylelab.controller;

import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.TemplateMapper;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController @RequestMapping("/api/v1/templates")
public class TemplateController {
    private final TemplateMapper mapper;
    public TemplateController(TemplateMapper mapper) { this.mapper=mapper; }
    @GetMapping public ApiResponse<?> list() { return ApiResponse.ok(mapper.findEnabled().stream().map(this::publicView).toList()); }
    @GetMapping("/{id}") public ApiResponse<?> detail(@PathVariable String id) {
        var template=mapper.findEnabledById(id);
        return template==null?ApiResponse.error(404,"模板不存在或已停用"):ApiResponse.ok(publicView(template));
    }
    private Map<String,Object> publicView(com.stylelab.model.TemplateRecord template){Map<String,Object> result=new LinkedHashMap<>();result.put("id",template.id());result.put("name",template.name());result.put("category",template.category());result.put("description",template.description());result.put("coverUrl",template.coverUrl());result.put("exampleUrl",template.exampleUrl());result.put("version",template.version());return result;}
}
