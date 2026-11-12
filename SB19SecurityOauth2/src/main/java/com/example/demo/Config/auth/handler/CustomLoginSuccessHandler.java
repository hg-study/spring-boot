package com.example.demo.Config.auth.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// =======================================
// 로그인 성공 핸들러
// 로그인 성공 시 처리
// =======================================

@Slf4j
// @Component : Bean 으로 등록해 SecurityConfig 에서 주입받아 사용함. 로그인 성공 시 실행됨. 권한에 따라 이동할 화면을 나눔
@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        log.info("★ CustomSuccessHandler's onAuthenticationSuccess invoke...");
//        response.sendRedirect("/");

        String redirectUrl ="/";
        for(GrantedAuthority authority : authentication.getAuthorities()){
            log.info("★ authority : "+ authority);
            String role = authority.getAuthority();
            if(role.contains("ROLE_ADMIN")) {
                // /admin 리다이렉트
                redirectUrl = "/admin";
                break;
            }else if(role.contains("ROLE_MANAGER")) {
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
