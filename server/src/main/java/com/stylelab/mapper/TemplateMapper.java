package com.stylelab.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import com.stylelab.model.TemplateRecord;

public interface TemplateMapper {
    @Select("SELECT id,name,category,description,cover_url,example_url,reference_image_id,version,enabled,complete,config_json FROM templates WHERE enabled=TRUE AND complete=TRUE ORDER BY category,name")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="reference_image_id",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    List<TemplateRecord> findEnabled();
    @Select("SELECT id,name,category,description,cover_url,example_url,reference_image_id,version,enabled,complete,config_json FROM templates WHERE id=#{id} AND enabled=TRUE AND complete=TRUE")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="reference_image_id",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    TemplateRecord findEnabledById(@Param("id") String id);
    @Select("SELECT id,name,category,description,cover_url,example_url,reference_image_id,version,enabled,complete,config_json FROM templates ORDER BY category,name")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="reference_image_id",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    List<TemplateRecord> findAll();
    @Select("SELECT id,name,category,description,cover_url,example_url,reference_image_id,version,enabled,complete,config_json FROM templates WHERE id=#{id}")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="reference_image_id",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    TemplateRecord findById(String id);
    @Insert("INSERT INTO templates(id,name,category,description,cover_url,example_url,reference_image_id,version,enabled,complete,config_json,created_at,updated_at) VALUES(#{id},#{name},#{category},#{description},#{coverUrl},#{exampleUrl},#{referenceImageId},#{version},#{enabled},#{complete},#{configJson},CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)") int insertTemplate(String id,String name,String category,String description,String coverUrl,String exampleUrl,String referenceImageId,String version,boolean enabled,boolean complete,String configJson);
    @Update("UPDATE templates SET name=#{name},category=#{category},description=#{description},cover_url=#{coverUrl},example_url=#{exampleUrl},reference_image_id=#{referenceImageId},version=#{version},enabled=#{enabled},complete=#{complete},config_json=#{configJson},updated_at=CURRENT_TIMESTAMP WHERE id=#{id}") int updateTemplate(String id,String name,String category,String description,String coverUrl,String exampleUrl,String referenceImageId,String version,boolean enabled,boolean complete,String configJson);
    @Update("UPDATE templates SET enabled=#{enabled},updated_at=CURRENT_TIMESTAMP WHERE id=#{id} AND (#{enabled}=FALSE OR complete=TRUE)") int setEnabled(String id,boolean enabled);
    @Update("UPDATE templates SET reference_image_id=#{imageId},updated_at=CURRENT_TIMESTAMP WHERE id=#{templateId}") int setReferenceImageId(String templateId,String imageId);
}
