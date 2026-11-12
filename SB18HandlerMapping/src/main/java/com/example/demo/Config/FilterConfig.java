package com.example.demo.Config;

import com.example.demo.Filter.MemoFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// =======================================
// 필터 등록 설정
// 직접 만든 서블릿 필터를 주소 패턴과 순서를 정해 등록
// =======================================

@Configuration
public class FilterConfig {

    // FilterRegistrationBean : 서블릿 필터를 스프링 부트에 등록하는 방법. @WebFilter 를 쓰려면 @ServletComponentScan 이 필요해서 이 방식을 많이 씀
    @Bean
    public FilterRegistrationBean<MemoFilter> memoFilter(){
        FilterRegistrationBean<MemoFilter> registrationBean =
            new FilterRegistrationBean<MemoFilter>();
        registrationBean.setFilter(new MemoFilter());
        registrationBean.addUrlPatterns("/memo/*");   // 적용할 주소
        registrationBean.setOrder(1);                 // 필터가 여러 개일 때의 실행 순서(작을수록 먼저)
        return registrationBean;
    }
}
