package com.stylelab.service;

import com.stylelab.mapper.ImageResourceMapper;
import com.stylelab.model.ImageResourceRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class LocalImageStorageService {
    private static final long MAX_SIZE = 10L * 1024 * 1024;
    private static final Set<String> TYPES = Set.of("content", "style", "result", "edited_result", "thumbnail", "template_reference");
    private final Path root;
    private final ImageResourceMapper mapper;

    public LocalImageStorageService(@Value("${stylelab.storage.local-root:./data/uploads}") String root, ImageResourceMapper mapper) {
        this.root = Paths.get(root).toAbsolutePath().normalize();
        this.mapper = mapper;
    }

    public Map<String,Object> save(String ownerId, String resourceType, MultipartFile file) throws IOException {
        if (!TYPES.contains(resourceType)) throw new IllegalArgumentException("不支持的图片用途");
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("请选择图片文件");
        if (file.getSize() > MAX_SIZE) throw new IllegalArgumentException("图片不能超过 10 MB");
        byte[] bytes = file.getBytes();
        String detectedType = detectType(bytes);
        BufferedImage image;
        try (InputStream input = new java.io.ByteArrayInputStream(bytes)) { image = ImageIO.read(input); }
        if (image == null) throw new IllegalArgumentException("图片损坏或无法读取");
        int width = image.getWidth(), height = image.getHeight();
        if (Math.min(width, height) < 256) throw new IllegalArgumentException("图片分辨率不能低于 256×256");
        if (Math.max(width, height) > 8192) throw new IllegalArgumentException("图片边长不能超过 8192 像素");

        String id = UUID.randomUUID().toString();
        String extension = "image/png".equals(detectedType) ? ".png" : ".jpg";
        Path directory = root.resolve(ownerId).resolve(resourceType).normalize();
        if (!directory.startsWith(root)) throw new IllegalArgumentException("非法存储路径");
        Files.createDirectories(directory);
        Path target = directory.resolve(id + extension);
        Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
        String relativePath = root.relativize(target).toString().replace('\\', '/');
        String originalName = Optional.ofNullable(file.getOriginalFilename()).orElse("image" + extension);
        String sha256 = sha256(bytes);
        mapper.insert(id, ownerId, resourceType, originalName, relativePath, detectedType, bytes.length, width, height, sha256);

        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", id); result.put("resourceType", resourceType); result.put("contentType", detectedType);
        result.put("sizeBytes", bytes.length); result.put("width", width); result.put("height", height);
        result.put("url", "/api/v1/files/" + id);
        return result;
    }

    public StoredImage loadOwned(String ownerId, String id) throws IOException {
        ImageResourceRecord row = mapper.findById(id);
        if (row == null) return null;
        if (!ownerId.equals(row.ownerId())) throw new SecurityException("无权访问该图片");
        return load(row);
    }

    public StoredImage loadForAdmin(String id) throws IOException {
        ImageResourceRecord row = mapper.findById(id);
        return row == null ? null : load(row);
    }

    public String copyAsResult(String ownerId, String sourceId) throws IOException {
        ImageResourceRecord source = mapper.findById(sourceId);
        if (source == null || !ownerId.equals(source.ownerId())) throw new SecurityException("无权复制该图片");
        Path sourcePath = root.resolve(source.storagePath()).normalize();
        if (!sourcePath.startsWith(root) || !Files.isRegularFile(sourcePath)) throw new IllegalArgumentException("源图片不存在");
        String id = UUID.randomUUID().toString();
        String extension = "image/png".equals(source.contentType()) ? ".png" : ".jpg";
        Path directory = root.resolve(ownerId).resolve("result").normalize();
        if (!directory.startsWith(root)) throw new IllegalArgumentException("非法存储路径");
        Files.createDirectories(directory);
        Path target = directory.resolve(id + extension);
        Files.copy(sourcePath, target, StandardCopyOption.COPY_ATTRIBUTES);
        String relativePath = root.relativize(target).toString().replace('\\', '/');
        mapper.insert(id, ownerId, "result", "mock-result" + extension, relativePath, source.contentType(), source.sizeBytes(), source.width(), source.height(), source.sha256());
        return id;
    }

    private StoredImage load(ImageResourceRecord row) throws IOException {
        Path path = root.resolve(row.storagePath()).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) return null;
        Resource resource = new UrlResource(path.toUri());
        return new StoredImage(resource, row.contentType());
    }

    private String detectType(byte[] bytes) {
        if (bytes.length >= 8 && bytes[0] == (byte)0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47) return "image/png";
        if (bytes.length >= 3 && bytes[0] == (byte)0xff && bytes[1] == (byte)0xd8 && bytes[2] == (byte)0xff) return "image/jpeg";
        throw new IllegalArgumentException("仅支持 JPG 或 PNG 图片");
    }

    private String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    public record StoredImage(Resource resource, String contentType) {}
}
