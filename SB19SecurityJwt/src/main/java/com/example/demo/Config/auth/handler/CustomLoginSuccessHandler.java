package com.example.demo.Config.auth.handler;

import com.example.demo.Config.auth.PrincipalDetails;
import com.example.demo.Config.auth.jwt.JWTProperties;
import com.example.demo.Config.auth.jwt.JWTTokenProvider;
import com.example.demo.Config.auth.jwt.TokenInfo;
import com.example.demo.Domain.Common.Entity.JwtToken;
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
import java.time.LocalDateTime;

// =======================================
// 로그인 성공 핸들러
// 토큰을 발급해 쿠키와 DB 에 저장
// =======================================

@Slf4j
@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    JWTTokenProvider jwtTokenProvider;

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        // 로그인 성공 시 토큰 발급 : accessToken 은 쿠키로 브라우저에 내려 주고, refreshToken 은 DB 에 저장함
        TokenInfo tokenInfo = jwtTokenProvider.generateToken(authentication);
        Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,tokenInfo.getAccessToken());

        cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    // 쿠키 유지 시간(초 단위라서 밀리초 상수를 1000 으로 나눔)
        cookie.setPath("/");    //쿠키 적용경로(/ : 모든경로)
        // HttpOnly : JavaScript 가 쿠키를 읽지 못하게 막아 XSS 로 토큰을 훔치는 것을 방지. HTTPS 환경에서는 setSecure(true)도 함께 씀
        cookie.setHttpOnly(true);
        response.addCookie(cookie); //응답정보에 쿠키 포함

        // Refresh-Token 보관 방법: 1) access-token 과 함께 전달 2) DB 저장 3) Redis 저장 1) access-token과 함께전달 2) refresh db저장 3) refresh Redis 서버 저장
        // 2) refresh db저장
        PrincipalDetails principalDetails = (PrincipalDetails)authentication.getPrincipal();
        String auth = principalDetails.getUserDTO().getRole();
        JwtToken tokenEntity = JwtToken.builder()
                .accessToken(tokenInfo.getAccessToken())
                .refreshToken(tokenInfo.getRefreshToken())
                .username(authentication.getName())
                .auth(auth)
                .createAt(LocalDateTime.now())
                .build();
        jwtTokenRepository.save(tokenEntity);

        log.info("★ CustomSuccessHandler's onAuthenticationSuccess invoke...");
//        response.sendRedirect("/");

        String redirectUrl = "/";
        for(GrantedAuthority authority : authentication.getAuthorities())
        {
            log.info("authority : " + authority);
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
