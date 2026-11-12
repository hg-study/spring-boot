package com.example.demo.Config.auth.provider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

// =======================================
// 네이버 사용자 정보
// 네이버 응답을 공통 규격으로 변환
// =======================================

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
// 네이버는 resultcode, message, response(실제 사용자 정보) 구조로 응답함
public class NaverUserInfo implements OAuth2UserInfo{

    private String resultcode;
    private String message;
    private Map<String,Object> response;

    @Override
    public String getName() {
        return (String)response.get("name");
    }

    @Override
    public String getEmail() {
        return (String)response.get("email");
    }

    @Override
    public String getProvider() {
        return "Naver";
    }

    @Override
    public String getProviderId() {
        return (String)response.get("id");
    }

    @Override
    public Map<String, Object> getAttributes() {
        return response;
    }
}
