package com.example.demo.Listener;

import org.springframework.context.ApplicationListener;

// =======================================
// 메모 등록 이벤트 리스너
// 메모 등록 이벤트가 발행되면 실행
// =======================================

public class MemoAddEventListener implements ApplicationListener<MemoAddEvent> {

    @Override
    public void onApplicationEvent(MemoAddEvent event) {
        System.out.println("[LISTENER] MEMO ADD EVENT"+event);
    }
}
