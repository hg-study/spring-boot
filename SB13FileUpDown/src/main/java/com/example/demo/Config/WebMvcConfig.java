package com.example.demo.Config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// =======================================
// 웹 MVC 설정
// 업로드 크기 제한과 정적 자원 경로를 지정
// =======================================

// @EnableWebMvc : Spring MVC 를 직접 설정하겠다는 뜻. 켜면 Spring Boot 의 기본 MVC 자동 설정(정적 자원 경로 등)이 꺼지므로 필요한 것을 직접 지정해야 함
// WebMvcConfigurer : MVC 설정을 하나씩 재정의하는 인터페이스
@Configuration
@EnableWebMvc
public class WebMvcConfig implements WebMvcConfigurer {

    // 멀티파트(파일 업로드) 설정. application.properties 의 spring.servlet.multipart.* 로도 같은 설정을 할 수 있음
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofGigabytes(1));       // 파일 하나의 최대 크기
        factory.setMaxRequestSize(DataSize.ofGigabytes(1));    // 요청 전체의 최대 크기
        factory.setFileSizeThreshold(DataSize.ofGigabytes(1)); // 이 크기를 넘으면 메모리 대신 디스크 임시 파일에 저장
        return factory.createMultipartConfig();
    }

    // 정적 자원 경로 지정 : /resources/css/** 로 요청하면 classpath 의 css 폴더에서 찾아 줌
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/css/**").addResourceLocations("classpath:/css/");
        registry.addResourceHandler("/resources/js/**").addResourceLocations("classpath:/js/");
    }
}
