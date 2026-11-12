package com.example.demo.Config.auth.jwt;

// =======================================
// 토큰 설정
// 만료 시간과 쿠키 이름 상수
// =======================================

// 토큰 설정 상수. 만료 시간은 밀리초, 쿠키 이름은 브라우저가 보관하는 이름
public class JWTProperties {

    public static final int ACCESS_TOKEN_EXPIRATION_TIME=1000*60*5;  // AccessToken 만료시간: 5분 (밀리초 단위)
    public static final int REFRESH_TOKEN_EXPIRATION_TIME=1000*60*10; // RefreshToken 만료시간: 10분 (밀리초 단위)
    public static final String ACCESS_TOKEN_COOKIE_NAME="access-token";
    public static final String REFRESH_TOKEN_COOKIE_NAME="refresh-token";
    
    // AccessToken 만료 시간과 쿠키 유지 시간은 다르게 둘 수도 있음(RefreshToken 을 따로 관리하는 경우)
    public static final int ACCESS_TOKEN_COOKIE_EXPIRATION_TIME=ACCESS_TOKEN_EXPIRATION_TIME;

}
