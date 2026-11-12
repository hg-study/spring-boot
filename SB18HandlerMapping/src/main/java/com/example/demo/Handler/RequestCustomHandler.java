package com.example.demo.Handler;

import org.springframework.web.bind.annotation.ResponseBody;

// =======================================
// 요청 매핑용 핸들러
// 어노테이션 없이 일반 클래스의 메서드를 요청 처리 메서드로 등록하는 예
// =======================================

// 클래스에는 @Controller 가 없고, WebMvcConfig 에서 리플렉션으로 메서드를 골라 주소에 직접 등록함
public class RequestCustomHandler {

    // 반환한 문자열이 뷰 이름
    public String helloWorld(){
        System.out.println("[HANDLER] RequestCustomHandler's helloWorld invoke..");
        return "memo/add";
    }

    // @ResponseBody 가 있으면 반환한 문자열이 응답 본문
    @ResponseBody
    public String helloWorld2(){
        System.out.println("[HANDLER] RequestCustomHandler's helloWorld2 invoke..");
        return "HELLOWORLD?";
    }
}
