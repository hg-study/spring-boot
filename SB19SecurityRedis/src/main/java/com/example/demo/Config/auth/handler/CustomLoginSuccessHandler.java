package com.example.demo.Config.auth.handler;

import com.example.demo.Config.auth.jwt.JWTProperties;
import com.example.demo.Config.auth.jwt.JWTTokenProvider;
import com.example.demo.Config.auth.jwt.TokenInfo;
import com.example.demo.Config.auth.redis.RedisUtil;
import com.example.demo.Domain.Common.Repository.JwtTokenRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// =======================================
// 로그인 성공 핸들러
// 토큰 발급, Redis 저장, 화면 이동
// =======================================

@Slf4j
@Component
// 로그인 성공 시 토큰을 발급하고 권한에 따라 이동할 화면을 나눔
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    JWTTokenProvider jwtTokenProvider;

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Autowired
    RedisUtil redisUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        // 로그인 성공 시 토큰 발급 : accessToken 은 쿠키로 내려 줌
        TokenInfo tokenInfo = jwtTokenProvider.generateToken(authentication);
        Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,tokenInfo.getAccessToken());

        cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    //accesstoken 유지시간
        cookie.setPath("/");    //쿠키 적용경로(/ : 모든경로)
        // HttpOnly : JavaScript 가 쿠키를 읽지 못하게 막아 XSS 로 토큰을 훔치는 것을 방지
        cookie.setHttpOnly(true);
        response.addCookie(cookie); //응답정보에 쿠키 포함

        // Refresh-Token 보관 방법: 1) access-token 과 함께 전달 2) DB 저장 3) Redis 저장 (이 단계는 3번)

        // refresh-token 은 Redis 에 "RT:사용자명" 키로 만료 시간(초)과 함께 저장함. 브라우저에는 사용자명을 쿠키로 내려 주어 이후 요청에서 어떤 키를 조회할지 알게 함
        Cookie usernameCookie = new Cookie("username",authentication.getName());
        usernameCookie.setMaxAge(JWTProperties.REFRESH_TOKEN_EXPIRATION_TIME/1000);
        usernameCookie.setPath("/");
        usernameCookie.setHttpOnly(true);
        response.addCookie(usernameCookie);

        redisUtil.setDataExpire("RT:"+authentication.getName(),tokenInfo.getRefreshToken(),JWTProperties.REFRESH_TOKEN_EXPIRATION_TIME/1000);

        log.info("★ CustomSuccessHandler's onAuthenticationSuccess invoke...");
//        response.sendRedirect("/");

        String redirectUrl = "/";
        for(GrantedAuthority authority : authentication.getAuthorities())
        {
            log.info("★ authority : " + authority);
            String role = authority.getAuthority(); //String
            if(role.contains("ROLE_ADMIN")){
                // /admin 리다이렉트
                redirectUrl = "/admin";
                break;
            }else if(role.contains("ROLE_MANAGER")){
                // /manager 리다이렉트
                redirectUrl = "/manager";
                break;
            }else{
                // /user 리다이렉트
                redirectUrl = "/user";
                break;
            }
        }
        response.sendRedirect(redirectUrl);

    }
}