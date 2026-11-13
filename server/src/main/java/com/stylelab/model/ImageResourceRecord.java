package com.stylelab.model;

import java.time.LocalDateTime;
public record ImageResourceRecord(String id, String ownerId, String resourceType, String originalName, String storagePath, String contentType, long sizeBytes, int width, int height, String sha256, String status, LocalDateTime createdAt) {}
