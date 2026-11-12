package com.example.demo.Config.auth.jwt;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 토큰 정보
// 발급한 토큰을 담는 객체
// =======================================

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
// 발급한 토큰 묶음. grantType 은 인증 방식 이름(Bearer)
public class TokenInfo {
    private String grantType;
    private String accessToken;
    private String refreshToken;
}
