package com.grade.dto;

/**
 * 登录成功返回信息。
 */
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;

    public LoginResponse(String token, Long userId, String username, String realName, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
    }

    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRealName() { return realName; }
    public String getRole() { return role; }
}
