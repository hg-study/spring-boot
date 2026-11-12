package com.example.demo.Config.auth.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

// =======================================
// 로그아웃 핸들러
// 로그아웃 시 세션 정리
// =======================================

@Slf4j
// @Component : Bean 으로 등록해 SecurityConfig 에서 주입받아 사용함. 로그아웃 처리 자체를 수행함. 세션을 없앰
@Component
public class CustomLogoutHandler implements LogoutHandler {

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        log.info("★ CustomLogoutHandler's logout invoke...");

        // 세션기반(Default)
        HttpSession session = request.getSession(false);
        if(session!=null)
            session.invalidate();

        // Token방식추가예정
    }
}
