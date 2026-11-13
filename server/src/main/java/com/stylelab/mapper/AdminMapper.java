package com.stylelab.mapper;
import org.apache.ibatis.annotations.*;
import com.stylelab.model.AdminRows;
import java.util.List;
import java.util.Map;
public interface AdminMapper {
    @Select("SELECT COUNT(*) FROM works") long countWorks();
    @Select("SELECT COUNT(*) FROM works WHERE review_status='pending'") long countPendingWorks();
    @Select("SELECT COUNT(*) FROM tasks") long countTasks();
    @Select("SELECT COUNT(*) FROM tasks WHERE status='success'") long countSuccessfulTasks();
    @Select("SELECT COUNT(*) FROM comments WHERE status='visible'") long countComments();
    @Select("SELECT w.id,w.title,w.author,w.template_name,w.review_status,w.publication_status,w.review_reason,w.result_image,t.result_image_id,w.created_at FROM works w LEFT JOIN tasks t ON t.id=w.task_id ORDER BY w.created_at DESC")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="title",javaType=String.class),@Arg(column="author",javaType=String.class),@Arg(column="template_name",javaType=String.class),@Arg(column="review_status",javaType=String.class),@Arg(column="publication_status",javaType=String.class),@Arg(column="review_reason",javaType=String.class),@Arg(column="result_image",javaType=String.class),@Arg(column="result_image_id",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    List<AdminRows.WorkRow> findWorks();
    @Select("SELECT w.id,w.title,w.author,w.template_name,w.review_status,w.publication_status,w.review_reason,w.result_image,t.result_image_id,w.created_at FROM works w LEFT JOIN tasks t ON t.id=w.task_id WHERE w.review_status=#{status} ORDER BY w.created_at DESC")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="title",javaType=String.class),@Arg(column="author",javaType=String.class),@Arg(column="template_name",javaType=String.class),@Arg(column="review_status",javaType=String.class),@Arg(column="publication_status",javaType=String.class),@Arg(column="review_reason",javaType=String.class),@Arg(column="result_image",javaType=String.class),@Arg(column="result_image_id",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    List<AdminRows.WorkRow> findWorksByStatus(String status);
    @Select("SELECT w.id,w.title,w.author,w.template_name,w.review_status,w.publication_status,w.review_reason,w.result_image,t.result_image_id,w.created_at FROM works w LEFT JOIN tasks t ON t.id=w.task_id WHERE w.id=#{id}")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="title",javaType=String.class),@Arg(column="author",javaType=String.class),@Arg(column="template_name",javaType=String.class),@Arg(column="review_status",javaType=String.class),@Arg(column="publication_status",javaType=String.class),@Arg(column="review_reason",javaType=String.class),@Arg(column="result_image",javaType=String.class),@Arg(column="result_image_id",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    AdminRows.WorkRow findWork(String id);
    @Select("SELECT w.id,w.task_id,w.owner_id,w.title,w.description,w.author,w.template_id,w.template_name,w.strength,w.mode,w.review_status,w.publication_status,w.review_reason,w.result_image,t.result_image_id,w.view_count,w.like_count,w.created_at,w.reviewed_at FROM works w LEFT JOIN tasks t ON t.id=w.task_id WHERE w.id=#{id}")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="task_id",javaType=String.class),@Arg(column="owner_id",javaType=String.class),@Arg(column="title",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="author",javaType=String.class),@Arg(column="template_id",javaType=String.class),@Arg(column="template_name",javaType=String.class),@Arg(column="strength",javaType=String.class),@Arg(column="mode",javaType=String.class),@Arg(column="review_status",javaType=String.class),@Arg(column="publication_status",javaType=String.class),@Arg(column="review_reason",javaType=String.class),@Arg(column="result_image",javaType=String.class),@Arg(column="result_image_id",javaType=String.class),@Arg(column="view_count",javaType=long.class),@Arg(column="like_count",javaType=long.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class),@Arg(column="reviewed_at",javaType=java.time.LocalDateTime.class)})
    AdminRows.WorkDetail findWorkDetail(String id);
    @Update("UPDATE works SET review_status=#{decision},publication_status=#{publicationStatus},review_reason=#{reason},reviewed_at=CURRENT_TIMESTAMP WHERE id=#{id}") int reviewWork(String id,String decision,String publicationStatus,String reason);
    @Insert("INSERT INTO work_reviews(work_id,admin_name,decision,reason,created_at) VALUES(#{workId},#{adminName},#{decision},#{reason},CURRENT_TIMESTAMP)") int insertWorkReview(String workId,String adminName,String decision,String reason);
    @Select("SELECT id,owner_name,template_name,status,progress,error_message,created_at FROM tasks ORDER BY created_at DESC")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="owner_name",javaType=String.class),@Arg(column="template_name",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="progress",javaType=int.class),@Arg(column="error_message",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    List<AdminRows.TaskRow> findTasks();
    @Select("SELECT id,work_id,author,content,status,created_at FROM comments ORDER BY created_at DESC")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="work_id",javaType=String.class),@Arg(column="author",javaType=String.class),@Arg(column="content",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    List<AdminRows.CommentRow> findComments();
    @Update("UPDATE comments SET status='deleted' WHERE id=#{id} AND status<>'deleted'") int deleteComment(String id);
    @Insert("INSERT INTO audit_logs(operator,action,target_type,target_id,detail,created_at) VALUES('admin',#{action},#{targetType},#{targetId},#{detail},CURRENT_TIMESTAMP)") void insertAudit(String action,String targetType,String targetId,String detail);
    @Select("SELECT id,operator,action,target_type,target_id,detail,created_at FROM audit_logs ORDER BY created_at DESC")
    @ConstructorArgs({@Arg(column="id",javaType=long.class),@Arg(column="operator",javaType=String.class),@Arg(column="action",javaType=String.class),@Arg(column="target_type",javaType=String.class),@Arg(column="target_id",javaType=String.class),@Arg(column="detail",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    List<AdminRows.AuditRow> findAuditLogs();
}
