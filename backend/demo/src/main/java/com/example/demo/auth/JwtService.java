package com.example.demo.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;
import com.example.demo.dto.CurrentUser;

@Service
public class JwtService {
    private final JsonMapper mapper;
    private final byte[] secret;
    private final long ttlSeconds;

    public JwtService(JsonMapper mapper,
            @Value("${app.jwt.secret:change-this-secret-before-deploying-warehouse-app}") String secret,
            @Value("${app.jwt.expiration-seconds:28800}") long ttlSeconds) {
        this.mapper = mapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
    }

    public String create(CurrentUser user) {
        try {
            String header = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mapper.writeValueAsBytes(java.util.Map.of("alg", "HS256", "typ", "JWT")));
            long now = Instant.now().getEpochSecond();
            java.util.Map<String, Object> claims = new java.util.HashMap<>();
            claims.put("sub", user.maNguoiDung());
            claims.put("username", user.tenDangNhap());
            claims.put("name", user.hoTen());
            claims.put("roleCode", user.maVaiTro());
            claims.put("roleName", user.tenVaiTro());
            claims.put("iat", now);
            claims.put("exp", now + ttlSeconds);
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));
            String unsigned = header + "." + payload;
            return unsigned + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(sign(unsigned));
        } catch (Exception e) {
            throw new IllegalStateException("Không thể tạo token đăng nhập", e);
        }
    }

    public CurrentUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3)
                return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] supplied = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(sign(unsigned), supplied))
                return null;
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> claims = mapper.readValue(Base64.getUrlDecoder().decode(parts[1]),
                    java.util.Map.class);
            long exp = ((Number) claims.get("exp")).longValue();
            if (Instant.now().getEpochSecond() >= exp)
                return null;
            return new CurrentUser(String.valueOf(claims.get("sub")), String.valueOf(claims.get("username")),
                    String.valueOf(claims.get("name")), String.valueOf(claims.get("roleCode")),
                    String.valueOf(claims.get("roleName")));
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
}
