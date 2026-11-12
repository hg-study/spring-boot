package com.example.demo.Scheduled;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// =======================================
// 스케줄 작업
// 정해진 주기나 시각에 자동으로 실행되는 메서드
// =======================================

// @Scheduled : 메서드를 주기적으로 실행함. 시작 클래스에 @EnableScheduling 이 있어야 동작하고, 매개변수가 없고 반환값이 없는 메서드여야 함
@Component
@Slf4j
public class ScheduledTasks {

    // fixedRate : 이전 작업의 시작 시각을 기준으로 일정 간격(밀리초)마다 실행. 작업이 오래 걸려도 간격은 시작 기준
    // @Scheduled(fixedRate = 3000)
    // public void task1(){
    //     log.info("task1...." + System.currentTimeMillis());
    // }

    // fixedDelay : 이전 작업이 끝난 시각을 기준으로 일정 간격 뒤에 다음 작업을 실행. 작업이 겹치지 않음
    // @Scheduled(fixedDelay = 3000)
    // public void task2(){
    //     log.info("task2...." + System.currentTimeMillis());
    // }

    // cron : 초 분 시 일 월 요일 6자리 표현식으로 시각을 지정. "0 * * * * *" 은 매분 0초에 실행
    @Scheduled(cron = "0 * * * * *")
    public void task3(){
        log.info("task3...." + System.currentTimeMillis());
    }
}
