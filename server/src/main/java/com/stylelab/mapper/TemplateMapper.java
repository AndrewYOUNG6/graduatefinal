package com.stylelab.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import com.stylelab.model.TemplateRecord;

public interface TemplateMapper {
    @Select("SELECT id,name,category,description,cover_url,example_url,version,enabled,complete,config_json FROM templates WHERE enabled=TRUE AND complete=TRUE ORDER BY category,name")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    List<TemplateRecord> findEnabled();
    @Select("SELECT id,name,category,description,cover_url,example_url,version,enabled,complete,config_json FROM templates WHERE id=#{id} AND enabled=TRUE AND complete=TRUE")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="name",javaType=String.class),@Arg(column="category",javaType=String.class),@Arg(column="description",javaType=String.class),@Arg(column="cover_url",javaType=String.class),@Arg(column="example_url",javaType=String.class),@Arg(column="version",javaType=String.class),@Arg(column="enabled",javaType=boolean.class),@Arg(column="complete",javaType=boolean.class),@Arg(column="config_json",javaType=String.class)})
    TemplateRecord findEnabledById(@Param("id") String id);
}
