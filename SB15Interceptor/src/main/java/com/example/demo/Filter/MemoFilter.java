package com.example.demo.Filter;

import jakarta.servlet.*;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

// =======================================
// 메모 필터
// /memo/* 요청의 앞뒤에서 실행되는 서블릿 필터
// =======================================

// 서블릿 필터 : 요청이 DispatcherServlet(스프링)에 도달하기 전과 응답이 나간 뒤에 실행됨. jakarta.servlet.Filter 를 구현
@Slf4j
public class MemoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        // 요청 전
        log.info("\n[FILTER] MemoFilter START");
        // 다음 필터 또는 DispatcherServlet 으로 요청을 넘김
        chain.doFilter(request,response);

        // 응답 후
        log.info("\n[FILTER] MemoFilter END");
    }
}
