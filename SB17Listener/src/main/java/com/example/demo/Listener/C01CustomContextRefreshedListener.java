package com.example.demo.Listener;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;

// =======================================
// 컨텍스트 갱신 리스너
// 스프링 컨테이너가 준비 완료되었을 때 실행
// =======================================

// ApplicationListener<이벤트 타입> : 해당 이벤트가 발행되면 onApplicationEvent 가 호출됨
// ContextRefreshedEvent : 컨테이너의 모든 Bean 이 만들어지고 초기화를 마쳤을 때 발행됨
public class C01CustomContextRefreshedListener implements ApplicationListener<ContextRefreshedEvent> {

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        System.out.println("C01CustomContextRefreshedListener's onApplicationEvent invoke.."+event);
    }
}
