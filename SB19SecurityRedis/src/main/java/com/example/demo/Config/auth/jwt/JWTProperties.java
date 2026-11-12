package com.example.demo.Config.auth.jwt;

// =======================================
// 토큰 설정
// 만료 시간과 쿠키 이름 상수
// =======================================

// 토큰 설정 상수. 만료 시간은 밀리초이고 쿠키 이름은 브라우저가 보관하는 이름
public class JWTProperties {

    public static final int ACCESS_TOKEN_EXPIRATION_TIME=1000*60*1;  // AccessToken 만료 시간: 1분 (밀리초). 테스트하기 쉽게 짧게 둠
    public static final int REFRESH_TOKEN_EXPIRATION_TIME=1000*60*2; // RefreshToken 만료 시간: 2분 (밀리초). 테스트용
    public static final String ACCESS_TOKEN_COOKIE_NAME="access-token";
    public static final String REFRESH_TOKEN_COOKIE_NAME="refresh-token";
    
    //AccessToken 만료시간 != AccessToken Cookie 만료시간
    //-> RefreshToken 을 따로 관리하는 경우
    public static final int ACCESS_TOKEN_COOKIE_EXPIRATION_TIME=ACCESS_TOKEN_EXPIRATION_TIME;

}
