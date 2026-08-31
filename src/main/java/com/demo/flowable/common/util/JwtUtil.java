package com.demo.flowable.common.util;

import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.ResultCode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * 基于 HMAC-SHA256 的 JWT 工具（零第三方依赖，标准 JWT 结构）。
 */
@Component
public class JwtUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String secret;
    private final long expireMillis;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expire-minutes}") long expireMinutes) {
        this.secret = secret;
        this.expireMillis = expireMinutes * 60_000L;
    }

    /**
     * 生成 token。
     *
     * @param userId   用户 ID
     * @param username 用户名
     */
    public String generate(String userId, String username) {
        try {
            long now = System.currentTimeMillis() / 1000;
            String header = b64Url(MAPPER.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = b64Url(MAPPER.writeValueAsBytes(Map.of(
                    "sub", userId,
                    "name", username,
                    "iat", now,
                    "exp", now + expireMillis / 1000)));
            String signingInput = header + "." + payload;
            return signingInput + "." + b64Url(hmac(signingInput.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("生成 token 失败", e);
        }
    }

    /**
     * 校验并解析 token，返回载荷。
     */
    public JwtPayload parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new BusinessException(ResultCode.UNAUTHORIZED);
            }
            String signingInput = parts[0] + "." + parts[1];
            byte[] expectSig = hmac(signingInput.getBytes(StandardCharsets.UTF_8));
            byte[] actualSig = b64UrlDecode(parts[2]);
            if (!MessageDigest.isEqual(expectSig, actualSig)) {
                throw new BusinessException(ResultCode.UNAUTHORIZED);
            }
            Map<String, Object> payload = MAPPER.readValue(b64UrlDecode(parts[1]), new TypeReference<>() {
            });
            long exp = ((Number) payload.get("exp")).longValue();
            if (exp < System.currentTimeMillis() / 1000) {
                throw new BusinessException(ResultCode.UNAUTHORIZED);
            }
            return new JwtPayload(String.valueOf(payload.get("sub")), String.valueOf(payload.get("name")), exp);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
    }

    private byte[] hmac(byte[] data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return mac.doFinal(data);
    }

    private static String b64Url(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private static byte[] b64UrlDecode(String s) {
        String padded = s + "=".repeat((4 - s.length() % 4) % 4);
        return Base64.getUrlDecoder().decode(padded);
    }

    /** JWT 载荷 */
    public record JwtPayload(String userId, String username, long exp) {
    }

    /** 常量时间比较，避免时序攻击 */
    private static final class MessageDigest {
        private static boolean isEqual(byte[] a, byte[] b) {
            return java.security.MessageDigest.isEqual(a, b);
        }
    }
}
