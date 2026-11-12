package com.example.demo.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// =======================================
// 메모 인터셉터
// /memo/** 요청에서 컨트롤러 실행 전후에 끼어들어 처리
// =======================================

// 인터셉터 : 스프링 MVC 안에서 컨트롤러 실행 전후에 끼어드는 객체. HandlerInterceptor 를 구현함
// 필터는 서블릿 컨테이너 영역이고, 인터셉터는 스프링 MVC 영역이라 handler(컨트롤러 메서드) 정보를 알 수 있음
@Slf4j
@Component
public class MemoInterceptor implements HandlerInterceptor {

    // 컨트롤러가 실행되기 전. true 를 반환하면 계속 진행하고, false 를 반환하면 여기서 끝남(로그인 검사 같은 접근 제한에 사용)
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("\n[INTERCEPTOR] Memo 컨트롤러 실행 전 : "+ request.getRequestURI());
        return true;
    }

    // 컨트롤러 실행이 끝난 뒤, 뷰가 만들어지기 전. ModelAndView 로 화면에 전달할 값을 바꿀 수 있음
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {
        log.info("\n[INTERCEPTOR] Memo 컨트롤러 실행 후 : "+ request.getRequestURI());
    }

    // 요청과 응답이 모두 끝난 뒤(뷰 렌더링 이후). 예외가 났어도 실행되므로 자원 정리에 사용
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        log.info("\n[INTERCEPTOR] Memo 컨트롤러 요청-응답 완료 후 : "+ request.getRequestURI());
    }
}
