package com.stylelab.mapper;

import org.apache.ibatis.annotations.*;
import com.stylelab.model.ImageResourceRecord;

public interface ImageResourceMapper {
    @Insert("INSERT INTO image_resources(id,owner_id,resource_type,original_name,storage_path,content_type,size_bytes,width,height,sha256,status,created_at) VALUES(#{id},#{ownerId},#{resourceType},#{originalName},#{storagePath},#{contentType},#{sizeBytes},#{width},#{height},#{sha256},'active',CURRENT_TIMESTAMP)")
    int insert(@Param("id") String id,@Param("ownerId") String ownerId,@Param("resourceType") String resourceType,@Param("originalName") String originalName,@Param("storagePath") String storagePath,@Param("contentType") String contentType,@Param("sizeBytes") long sizeBytes,@Param("width") int width,@Param("height") int height,@Param("sha256") String sha256);
    @Select("SELECT id,owner_id,resource_type,original_name,storage_path,content_type,size_bytes,width,height,sha256,status,created_at FROM image_resources WHERE id=#{id} AND status='active'")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="owner_id",javaType=String.class),@Arg(column="resource_type",javaType=String.class),@Arg(column="original_name",javaType=String.class),@Arg(column="storage_path",javaType=String.class),@Arg(column="content_type",javaType=String.class),@Arg(column="size_bytes",javaType=long.class),@Arg(column="width",javaType=int.class),@Arg(column="height",javaType=int.class),@Arg(column="sha256",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    ImageResourceRecord findById(@Param("id") String id);
    @Select("SELECT id,owner_id,resource_type,original_name,storage_path,content_type,size_bytes,width,height,sha256,status,created_at FROM image_resources WHERE id=#{id} AND resource_type='template_reference' AND status='active'")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="owner_id",javaType=String.class),@Arg(column="resource_type",javaType=String.class),@Arg(column="original_name",javaType=String.class),@Arg(column="storage_path",javaType=String.class),@Arg(column="content_type",javaType=String.class),@Arg(column="size_bytes",javaType=long.class),@Arg(column="width",javaType=int.class),@Arg(column="height",javaType=int.class),@Arg(column="sha256",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    ImageResourceRecord findActiveTemplateReference(@Param("id") String id);
}
