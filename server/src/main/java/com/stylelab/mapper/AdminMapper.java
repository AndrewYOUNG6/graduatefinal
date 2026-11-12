package com.stylelab.mapper;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;
public interface AdminMapper {
    @Select("SELECT COUNT(*) FROM works") long countWorks();
    @Select("SELECT COUNT(*) FROM works WHERE review_status='pending'") long countPendingWorks();
    @Select("SELECT COUNT(*) FROM tasks") long countTasks();
    @Select("SELECT COUNT(*) FROM tasks WHERE status='success'") long countSuccessfulTasks();
    @Select("SELECT COUNT(*) FROM comments WHERE status='visible'") long countComments();
    @Select("SELECT id,title,author,template_name AS templateName,review_status AS reviewStatus,publication_status AS publicationStatus,review_reason AS reviewReason,result_image AS resultImage,created_at AS createdAt FROM works ORDER BY created_at DESC") List<Map<String,Object>> findWorks();
    @Select("SELECT id,title,author,template_name AS templateName,review_status AS reviewStatus,publication_status AS publicationStatus,review_reason AS reviewReason,result_image AS resultImage,created_at AS createdAt FROM works WHERE review_status=#{status} ORDER BY created_at DESC") List<Map<String,Object>> findWorksByStatus(String status);
    @Select("SELECT id,title,review_status AS reviewStatus,publication_status AS publicationStatus FROM works WHERE id=#{id}") Map<String,Object> findWork(String id);
    @Update("UPDATE works SET review_status=#{decision},publication_status=#{publicationStatus},review_reason=#{reason},reviewed_at=CURRENT_TIMESTAMP WHERE id=#{id}") int reviewWork(String id,String decision,String publicationStatus,String reason);
    @Select("SELECT id,owner_name AS ownerName,template_name AS templateName,status,progress,error_message AS errorMessage,created_at AS createdAt FROM tasks ORDER BY created_at DESC") List<Map<String,Object>> findTasks();
    @Select("SELECT id,work_id AS workId,author,content,status,created_at AS createdAt FROM comments ORDER BY created_at DESC") List<Map<String,Object>> findComments();
    @Update("UPDATE comments SET status='deleted' WHERE id=#{id} AND status<>'deleted'") int deleteComment(String id);
    @Insert("INSERT INTO audit_logs(operator,action,target_type,target_id,detail,created_at) VALUES('admin',#{action},#{targetType},#{targetId},#{detail},CURRENT_TIMESTAMP)") void insertAudit(String action,String targetType,String targetId,String detail);
    @Select("SELECT id,operator,action,target_type AS targetType,target_id AS targetId,detail,created_at AS createdAt FROM audit_logs ORDER BY created_at DESC") List<Map<String,Object>> findAuditLogs();
}
