package com.course.library.service;

import com.course.library.dto.LoginRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * 创建认证服务。
     *
     * @param jdbcTemplate 数据库访问模板
     */
    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 校验用户名和密码。
     *
     * @param request 登录请求参数
     * @return 登录成功后的用户信息
     */
    public Map<String, Object> login(LoginRequest request) {
        String sql = """
                SELECT id, username, role, real_name AS realName
                FROM sys_user
                WHERE username = ? AND password = ?
                """;
        List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, request.username(), request.password());
        if (users.isEmpty()) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return users.get(0);
    }
}
