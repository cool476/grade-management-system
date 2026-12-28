package com.grade.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 JWT 工具（HS256），仅依赖 JDK，完成令牌签发与校验。
 */
@Component
public class JwtUtil {

    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

    @Value("${myapp.jwt.secret}")
    private String secret;

    @Value("${myapp.jwt.expire-hours:12}")
    private long expireHours;

    /**
     * 生成访问令牌。
     */
    public String createToken(Long userId, String username, String role) {
        long exp = System.currentTimeMillis() + expireHours * 3600 * 1000;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"userId\":" + userId + ",\"username\":\"" + escape(username)
                + "\",\"role\":\"" + escape(role) + "\",\"exp\":" + exp + "}";
        String headB64 = ENC.encodeToString(header.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = ENC.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(headB64 + "." + payloadB64);
        return headB64 + "." + payloadB64 + "." + signature;
    }

    /**
     * 解析并校验令牌，返回载荷；校验失败抛出 BusinessException。
     */
    public Claims parse(String token) {
        if (token == null || !token.contains(".")) {
            throw new BusinessException(401, "登录状态无效，请重新登录");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BusinessException(401, "登录状态无效，请重新登录");
        }
        String expected = sign(parts[0] + "." + parts[1]);
        if (!expected.equals(parts[2])) {
            throw new BusinessException(401, "令牌校验失败，请重新登录");
        }
        String payload = new String(DEC.decode(parts[1]), StandardCharsets.UTF_8);
        long exp = Long.parseLong(extract(payload, "\"exp\":(\\d+)"));
        if (System.currentTimeMillis() > exp) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        Long userId = Long.valueOf(extract(payload, "\"userId\":(\\d+)"));
        String username = extract(payload, "\"username\":\"([^\"]*)\"");
        String role = extract(payload, "\"role\":\"([^\"]*)\"");
        return new Claims(userId, username, role);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(key);
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return ENC.encodeToString(raw);
        } catch (Exception e) {
            throw new BusinessException("令牌生成失败");
        }
    }

    private String extract(String json, String regex) {
        Matcher m = Pattern.compile(regex).matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        throw new BusinessException(401, "令牌内容不完整");
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * 令牌载荷。
     */
    public static class Claims {
        private final Long userId;
        private final String username;
        private final String role;

        public Claims(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public String getRole() {
            return role;
        }
    }
}
