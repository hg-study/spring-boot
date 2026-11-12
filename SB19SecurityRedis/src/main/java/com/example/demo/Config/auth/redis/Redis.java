package com.example.demo.Config.auth.redis;

import com.example.demo.Config.auth.jwt.JWTProperties;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.redis.core.RedisHash;

// =======================================
// Redis 해시
// refresh-token 을 담는 Redis 객체
// =======================================

// @RedisHash : Redis 에 저장되는 객체. value 는 키 접두어(JwtToken:사용자명), timeToLive 는 저장 유지 시간(초)이라 refresh-token 이 만료되면 Redis 가 자동으로 지움
// 주의: timeToLive 는 초 단위인데 상수는 밀리초라서 이 클래스를 실제로 저장에 쓰려면 단위를 맞춰야 함. 이 프로젝트는 RedisUtil 로 직접 저장함
@RedisHash(value = "JwtToken", timeToLive = JWTProperties.REFRESH_TOKEN_EXPIRATION_TIME)
@AllArgsConstructor
@Data
public class Redis {
    @Id
    private String username;
    private String refreshToken;
}
