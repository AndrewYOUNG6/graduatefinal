package com.stylelab.controller;

import com.stylelab.auth.UserContext;
import com.stylelab.common.ApiResponse;
import com.stylelab.service.LocalImageStorageService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController @RequestMapping("/api/v1/files")
public class FileController {
    private final LocalImageStorageService storage;
    public FileController(LocalImageStorageService storage) { this.storage=storage; }

    @PostMapping(value="/images", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<?> upload(@RequestParam("resourceType") String resourceType, @RequestPart("file") MultipartFile file) throws IOException {
        return ApiResponse.ok(storage.save(UserContext.requireUserId(), resourceType, file));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> read(@PathVariable String id) throws IOException {
        var image=storage.loadOwned(UserContext.requireUserId(), id);
        if(image==null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(CacheControl.noStore()).body(image.resource());
    }
}
