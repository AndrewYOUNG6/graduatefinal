package com.stylelab.model;

import java.time.LocalDateTime;

public final class BusinessRows {
    private BusinessRows() {}
    public record TaskRow(String id,String ownerId,String mode,String templateId,String templateName,String strength,String status,int progress,
                          String contentImageId,String styleImageId,String resultImageId,String errorCode,String errorMessage,String retryOf,
                          boolean favorite,String publicationStatus,LocalDateTime createdAt,LocalDateTime startedAt,LocalDateTime finishedAt) {}
    public record WorkerJobRow(String id,String ownerId,String mode,String templateId,String templateName,String strength,String contentImageId,
                               String styleImageId,String paramSnapshot,int attemptCount) {}
    public record WorkRow(String id,String taskId,String ownerId,String title,String description,String author,String templateId,String template,
                          String strength,String mode,String reviewStatus,String publicationStatus,String reviewReason,String resultImageId,
                          long views,long likes,long commentCount,boolean liked,LocalDateTime createdAt,LocalDateTime publishedAt,LocalDateTime reviewedAt) {}
    public record CommentRow(String id,String workId,String authorId,String author,String content,LocalDateTime createdAt) {}
}
