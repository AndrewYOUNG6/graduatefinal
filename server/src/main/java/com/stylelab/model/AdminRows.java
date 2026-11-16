package com.stylelab.model;

import java.time.LocalDateTime;

public final class AdminRows {
    private AdminRows() {}
    public record WorkRow(String id, String title, String author, String templateName, String reviewStatus, String publicationStatus, String reviewReason, String resultImage, String resultImageId, LocalDateTime createdAt) {}
    public record WorkDetail(String id, String taskId, String ownerId, String title, String description, String author,
                             String templateId, String templateName, String strength, String mode,
                             String reviewStatus, String publicationStatus, String reviewReason,
                             String resultImage, String resultImageId, long viewCount, long likeCount,
                             LocalDateTime createdAt, LocalDateTime reviewedAt) {}
    public record TaskRow(String id, String ownerName, String templateName, String status, int progress, String errorMessage, LocalDateTime createdAt) {}
    public record TaskDetail(String id,String ownerId,String ownerName,String mode,String templateId,String templateName,String strength,String status,int progress,
                             String contentImageId,String styleImageId,String resultImageId,String paramSnapshot,String errorCode,String errorMessage,
                             String workerId,LocalDateTime leaseUntil,LocalDateTime heartbeatAt,int attemptCount,String retryOf,
                             LocalDateTime createdAt,LocalDateTime startedAt,LocalDateTime finishedAt) {}
    public record CommentRow(String id,String workId,String workTitle,String author,String content,String status,String reviewReason,String reviewedBy,LocalDateTime reviewedAt,LocalDateTime createdAt) {}
    public record WorkReviewRow(long id,String workId,String adminName,String decision,String reason,LocalDateTime createdAt) {}
    public record AuditRow(long id, String operator, String action, String targetType, String targetId, String detail, LocalDateTime createdAt) {}
}
