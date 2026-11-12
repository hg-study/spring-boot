package com.example.demo.Config.auth.handler;

import com.example.demo.Config.auth.jwt.JWTProperties;
import com.example.demo.Config.auth.redis.RedisUtil;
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
// Redis 토큰과 쿠키 삭제
// =======================================

// 로그아웃 후 토큰을 지우고 로그인 화면으로 이동
@Slf4j @Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Autowired
    RedisUtil redisUtil;

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "jpaTransactionManager")
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        log.info("★ CustomLogoutSuccessHandler's onLogoutSuccess invoke...");

        // 로그아웃 시 access-token 쿠키를 찾아 Redis 의 refresh-token 과 쿠키를 모두 지움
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
            // Redis 의 refresh-token 삭제
            redisUtil.delete("RT:"+authentication.getName());

            //access-token 쿠키 제거
            Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,null);
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);

            Cookie cookie2 = new Cookie("username",null);
            cookie2.setMaxAge(0);
            cookie2.setPath("/");
            response.addCookie(cookie2);
        }

        response.sendRedirect("/login?logout="+ URLEncoder.encode("로그아웃 성공","utf-8"));
    }
}
