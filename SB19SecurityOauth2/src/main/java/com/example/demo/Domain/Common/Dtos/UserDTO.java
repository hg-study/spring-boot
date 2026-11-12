package com.example.demo.Domain.Common.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {
    private String username;
    private String password;
    private String role;

    // OAuth2 Client Info
    // 소셜 로그인 제공자 이름(Kakao, Naver, Google)과 그쪽에서의 사용자 번호
    private String provider;
    private String providerId;
}
