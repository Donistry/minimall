package com.minimall.mapper;

import com.minimall.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users (username, password, nickname, phone, role) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{phone}, #{role})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);

    @Update("UPDATE users SET nickname = #{nickname}, phone = #{phone}, avatar = #{avatar} WHERE id = #{id}")
    int updateProfile(User user);
}
