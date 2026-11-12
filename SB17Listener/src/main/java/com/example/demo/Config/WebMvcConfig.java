package com.example.demo.Config;

import com.example.demo.Interceptor.MemoInterceptor;
import com.example.demo.Listener.C01CustomContextRefreshedListener;
import com.example.demo.Listener.C02RequestHandledEventListener;
import com.example.demo.Listener.MemoAddEventListener;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// =======================================
// 웹 MVC 설정
// 인터셉터를 등록하고 이벤트 리스너를 Bean 으로 등록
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

    // ===== 리스너(이벤트 리스너) 등록 : ApplicationListener 구현체를 Bean 으로 등록하면 해당 이벤트가 발행될 때 호출됨 =====

    @Bean
    public C01CustomContextRefreshedListener c01CustomContextRefreshedListener() {
        return new C01CustomContextRefreshedListener();
    }

    @Bean
    public C02RequestHandledEventListener c02RequestHandledEventListener() {
        return new C02RequestHandledEventListener();
    }

    @Bean
    public MemoAddEventListener memoAddEventListener() {
        return new MemoAddEventListener();
    }
}
