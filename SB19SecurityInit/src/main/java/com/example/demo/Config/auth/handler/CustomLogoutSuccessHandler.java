package com.example.demo.Config.auth.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import java.io.IOException;
import java.net.URLEncoder;

// =======================================
// 로그아웃 성공 핸들러
// 로그아웃 후 이동
// =======================================

@Slf4j
// 로그아웃이 끝난 뒤 실행됨
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        log.info("★ CustomLogoutSuccessHandler's onLogoutSuccess invoke...");
        response.sendRedirect("/login?logout="+ URLEncoder.encode("로그아웃 성공","utf-8"));
    }
}
