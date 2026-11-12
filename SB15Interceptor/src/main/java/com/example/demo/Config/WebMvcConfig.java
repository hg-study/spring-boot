package com.example.demo.Config;

import com.example.demo.Interceptor.MemoInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// =======================================
// 웹 MVC 설정
// 인터셉터를 주소 패턴으로 등록
// =======================================

// @EnableWebMvc : Spring MVC 를 직접 설정함(Boot 의 기본 MVC 자동 설정이 꺼짐). WebMvcConfigurer 로 필요한 설정만 재정의
@Configuration
@EnableWebMvc
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    MemoInterceptor memoInterceptor;

    // 인터셉터 등록 : addPathPatterns 는 적용할 주소, excludePathPatterns 는 제외할 주소(정적 자원)
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(memoInterceptor)
                .addPathPatterns("/memo/**")
                .excludePathPatterns("/resources/css/**","/resources/js/**");
    }
}
