package com.minimall.service;

import com.minimall.dto.Result;
import com.minimall.entity.User;
import com.minimall.mapper.UserMapper;
import com.minimall.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 注册
    public Result<?> register(String username, String password, String nickname) {
        // 校验用户名是否已存在
        if (userMapper.findByUsername(username) != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));   // BCrypt 加密
        user.setNickname(nickname != null ? nickname : username);
        user.setRole("BUYER");                         // 默认买家

        userMapper.insert(user);
        return Result.success("注册成功");
    }

    // 登录
    public Result<?> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        // 生成 JWT
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);       // 返回用户信息（密码已被 @JsonIgnore 排除）
        return Result.success(data);
    }

    // 获取用户信息
    public Result<?> getProfile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }
}
