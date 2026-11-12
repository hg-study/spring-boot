package com.example.demo.Domain.Common.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

// =======================================
// AOP 테스트 서비스
// Aspect 가 적용되는 대상(타겟) 메서드
// =======================================

@Service
@Slf4j
public class AopTestService {

    public String run1(String param){
        log.info("[AopTestService] run1 invoke..!");
        return "param : " + param;
    }

    public String run2(String param){
        log.info("[AopTestService] run2 invoke..!");
        return "param : " + param;
    }
}
