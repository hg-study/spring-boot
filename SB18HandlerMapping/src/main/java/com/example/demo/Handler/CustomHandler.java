package com.example.demo.Handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.Controller;

// =======================================
// 사용자 정의 핸들러
// 어노테이션 없이 Controller 인터페이스로 만든 요청 처리 객체
// =======================================

// 핸들러 : 요청을 실제로 처리하는 객체. @Controller 의 메서드도 핸들러이며, 이 클래스는 옛 방식(Controller 인터페이스)으로 만든 핸들러
// HandlerMapping 이 요청 주소에 맞는 핸들러를 찾아 주고, HandlerAdapter 가 그 핸들러를 실행함
public class CustomHandler implements Controller {

    @Override
    public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        System.out.println("[CUSTOM_HANDLER] CustomHandler's handleRequest invoke...");
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("memo/add");
        return modelAndView;
    }
}
