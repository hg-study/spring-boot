package com.example.demo.Listener;

import org.springframework.context.ApplicationListener;
import org.springframework.web.context.support.RequestHandledEvent;

// =======================================
// 요청 처리 완료 리스너
// 웹 요청 하나의 처리가 끝날 때마다 실행
// =======================================

// RequestHandledEvent : 요청 처리가 끝날 때마다 스프링이 발행하는 이벤트. 요청 주소, 처리 시간 등의 정보를 담음
public class C02RequestHandledEventListener implements ApplicationListener<RequestHandledEvent> {

    @Override
    public void onApplicationEvent(RequestHandledEvent event) {
        System.out.println("C02RequestHandledEventListener's onApplicationEvent invoke...."+event.getSource());
    }
}
