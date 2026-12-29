package com.minimall.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;

@Data    // Lombok 自动生成 getter/setter/toString
public class User {
    private Long id;
    private String username;

    @JsonIgnore    // 序列化时忽略密码（API 返回不带密码）
    private String password;

    private String nickname;
    private String phone;
    private String avatar;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
