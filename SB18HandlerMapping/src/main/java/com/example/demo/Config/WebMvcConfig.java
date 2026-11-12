package com.example.demo.Config;

import com.example.demo.Interceptor.MemoInterceptor;
import com.example.demo.Handler.CustomHandler;
import com.example.demo.Handler.RequestCustomHandler;
import com.example.demo.Listener.C01CustomContextRefreshedListener;
import com.example.demo.Listener.C02RequestHandledEventListener;
import com.example.demo.Listener.MemoAddEventListener;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.handler.BeanNameUrlHandlerMapping;
import org.springframework.web.servlet.handler.SimpleUrlHandlerMapping;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// =======================================
// 웹 MVC 설정
// 인터셉터, 이벤트 리스너, 사용자 정의 핸들러 매핑을 등록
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

    // ===== 핸들러 매핑(HandlerMapping) : 요청 주소와 핸들러를 연결하는 규칙. 여러 개를 등록하면 우선순위(order)에 따라 차례로 찾음 =====

    // 1) BeanNameUrlHandlerMapping : 요청 주소와 같은 이름을 가진 Bean 을 핸들러로 사용함
    @Bean
    BeanNameUrlHandlerMapping beanNameUrlHandlerMapping(){
        System.out.println("[HANDLER_MAPPER] beanNameUrlHandlerMapping init..");
        return new BeanNameUrlHandlerMapping();
    }

    // Bean 이름이 "/custom_01" 이므로 /custom_01 요청을 이 핸들러가 처리함
    @Bean(name="/custom_01")
    public CustomHandler customHandler(){
        return new CustomHandler();
    }

    // 2) SimpleUrlHandlerMapping : 주소와 핸들러를 Map 으로 직접 연결함. Spring 이 정적 자원에 쓰는 기본 매핑도 이 종류이고, 개발자가 매핑을 추가할 수 있음
    @Bean
    SimpleUrlHandlerMapping simpleUrlHandlerMapping(){
        SimpleUrlHandlerMapping handlerMapping = new SimpleUrlHandlerMapping();

        Map<String, Object> map = new HashMap<>();
        map.put("/custom_02", new CustomHandler());

        handlerMapping.setUrlMap(map);
        handlerMapping.setOrder(0);   // 우선순위 (작을수록 먼저 찾음)

        return handlerMapping;
    }

    // 3) RequestMappingHandlerMapping : @RequestMapping 이 붙은 컨트롤러 메서드를 찾는 기본 매핑. 직접 등록하면 어노테이션 없이도 메서드를 주소에 연결할 수 있음
    @Bean
    RequestMappingHandlerMapping requestMappingHandlerMapping2() throws NoSuchMethodException {
        RequestMappingHandlerMapping handlerMapping = new RequestMappingHandlerMapping();

        // 실행할 메서드를 리플렉션으로 선택
        Method method = RequestCustomHandler.class.getMethod("helloWorld");

        // 요청 조건 : GET /custom_03
        RequestMappingInfo info = RequestMappingInfo
                .paths("/custom_03")
                .methods(RequestMethod.GET)
                .build();

        // 핸들러 객체와 메서드를 등록
        handlerMapping.registerMapping(info, new RequestCustomHandler(),method);

        return handlerMapping;
    }

    // 같은 방식으로 문자열 응답(@ResponseBody) 메서드를 /custom_04 에 등록. produces 로 응답 형식을 지정
    @Bean
    RequestMappingHandlerMapping requestMappingHandlerMapping3() throws NoSuchMethodException {
        RequestMappingHandlerMapping handlerMapping = new RequestMappingHandlerMapping();

        Method method = RequestCustomHandler.class.getMethod("helloWorld2");

        RequestMappingInfo info = RequestMappingInfo
                .paths("/custom_04")
                .methods(RequestMethod.GET)
                .produces(MediaType.APPLICATION_JSON_VALUE)
                .build();

        handlerMapping.registerMapping(info, new RequestCustomHandler(),method);

        return handlerMapping;
    }
}
