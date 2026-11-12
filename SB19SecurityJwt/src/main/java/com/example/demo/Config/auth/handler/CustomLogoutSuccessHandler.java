package com.example.demo.Config.auth.handler;

import com.example.demo.Config.auth.jwt.JWTProperties;
import com.example.demo.Domain.Common.Repository.JwtTokenRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;

// =======================================
// 로그아웃 성공 핸들러
// 토큰 삭제 후 이동
// =======================================

@Slf4j @Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "jpaTransactionManager")
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        log.info("★ CustomLogoutSuccessHandler's onLogoutSuccess invoke...");

        // 로그아웃 시 access-token 쿠키를 찾아 DB 의 토큰 기록을 지우고 쿠키도 만료시킴
        String token = null;

        Cookie[] cookies = request.getCookies();
        if(cookies!=null)
        {
            token = Arrays.stream(cookies)
                    .filter((cookie)->{return cookie.getName().equals(JWTProperties.ACCESS_TOKEN_COOKIE_NAME);})
                    .findFirst()
                    .map((cookie)->{return cookie.getValue();})
                    .orElse(null);
        }
        if(token!=null){
            //db 삭제
            jwtTokenRepository.deleteByAccessToken(token);

            //access-token 쿠키 제거
            Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,null);
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);
        }

        response.sendRedirect("/login?logout="+ URLEncoder.encode("로그아웃 성공","utf-8"));
    }
}
