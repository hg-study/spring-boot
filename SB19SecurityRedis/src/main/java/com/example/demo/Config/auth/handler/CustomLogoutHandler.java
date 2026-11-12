package com.example.demo.Config.auth.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

// =======================================
// 로그아웃 핸들러
// 세션 방식 로그아웃(JWT 에서는 사용하지 않음)
// =======================================

@Slf4j  @Component
public class CustomLogoutHandler implements LogoutHandler {

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        log.info("★ CustomLogoutHandler's logout invoke...");

        // 세션을 쓰지 않으므로 세션 삭제 대신 LogoutSuccessHandler 에서 토큰을 지움
//        // 세션기반(Default)
//        HttpSession session = request.getSession(false);
//        if(session!=null)
//            session.invalidate();

        // Token방식추가예정
    }
}
