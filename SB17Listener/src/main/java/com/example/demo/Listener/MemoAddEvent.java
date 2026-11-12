package com.example.demo.Listener;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.springframework.context.ApplicationEvent;

// =======================================
// 메모 등록 이벤트
// 메모가 등록되었음을 알리는 사용자 정의 이벤트
// =======================================

// 사용자 정의 이벤트 : ApplicationEvent 를 상속해 필요한 데이터(메모)를 담음. 서비스에서 publishEvent 로 발행함
public class MemoAddEvent extends ApplicationEvent {

    private MemoDTO dto;

    public MemoAddEvent(Object source, MemoDTO dto){
        super(source);   // source : 이벤트를 발행한 객체
        this.dto=dto;
    }

    @Override
    public String toString() {
        return "MemoAddEvent{" +
                "dto=" + dto +
                '}';
    }
}
