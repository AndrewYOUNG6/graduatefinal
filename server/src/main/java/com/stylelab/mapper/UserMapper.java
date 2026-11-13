package com.stylelab.mapper;

import org.apache.ibatis.annotations.*;
import com.stylelab.model.UserRecord;

public interface UserMapper {
    @Select("SELECT id,openid,nickname,avatar_url,status,created_at FROM users WHERE openid=#{openid}")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="openid",javaType=String.class),@Arg(column="nickname",javaType=String.class),@Arg(column="avatar_url",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    UserRecord findByOpenid(@Param("openid") String openid);
    @Select("SELECT id,openid,nickname,avatar_url,status,created_at FROM users WHERE id=#{id}")
    @ConstructorArgs({@Arg(column="id",javaType=String.class),@Arg(column="openid",javaType=String.class),@Arg(column="nickname",javaType=String.class),@Arg(column="avatar_url",javaType=String.class),@Arg(column="status",javaType=String.class),@Arg(column="created_at",javaType=java.time.LocalDateTime.class)})
    UserRecord findById(@Param("id") String id);
    @Insert("INSERT INTO users(id,openid,nickname,avatar_url,status,created_at,updated_at) VALUES(#{id},#{openid},#{nickname},#{avatarUrl},'active',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)")
    int insert(@Param("id") String id,@Param("openid") String openid,@Param("nickname") String nickname,@Param("avatarUrl") String avatarUrl);
    @Update("UPDATE users SET nickname=#{nickname},avatar_url=#{avatarUrl},updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateProfile(@Param("id") String id,@Param("nickname") String nickname,@Param("avatarUrl") String avatarUrl);
}
