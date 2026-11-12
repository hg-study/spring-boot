package com.example.demo.Aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

// =======================================
// 로깅 Aspect
// 서비스 메서드의 실행 전후에 로그와 실행 시간을 공통으로 처리
// =======================================

// AOP(Aspect Oriented Programming, 관점 지향 프로그래밍) : 로깅, 트랜잭션, 보안처럼 여러 곳에 반복되는 공통 기능(관심사)을 핵심 로직에서 분리해 따로 정의하는 방식
// Aspect : 공통 기능을 담은 클래스. 스프링이 Bean 을 프록시로 감싸 대상 메서드가 호출될 때 Aspect 의 코드를 끼워 넣음
// @Aspect 로 Aspect 임을 알리고 @Component 로 Bean 에 등록함
@Component
@Slf4j
@Aspect
public class LoggingAspect {

    // 포인트컷(Pointcut) : 어떤 메서드에 적용할지 고르는 표현식
    // execution(* 패키지.클래스.메서드(..)) : * 는 모든 반환 타입, 메서드 자리의 * 는 모든 메서드, (..) 는 모든 매개변수
    // 예) Service 패키지의 모든 클래스의 모든 메서드 : "execution(* com.example.demo.Domain.Common.Service.*.*(..))"

    // @Before : 대상 메서드가 실행되기 전에 실행됨. JoinPoint 로 호출 정보(메서드 이름, 인자)를 얻음
    @Before("execution(* com.example.demo.Domain.Common.Service.AopTestService.run1(..))")
    public void loggingBefore(JoinPoint joinPoint){
        log.info("[AOP] BEFORE..." + joinPoint);
    }

    // @After : 대상 메서드가 끝난 뒤 실행됨. 예외가 나도 실행됨(finally 와 비슷)
    @After("execution(* com.example.demo.Domain.Common.Service.AopTestService.run1(..))")
    public void loggingAfter(JoinPoint joinPoint){
        log.info("[AOP] AFTER..." + joinPoint);
    }

    // @Around : 대상 메서드의 앞과 뒤를 모두 감쌈. ProceedingJoinPoint.proceed() 로 대상 메서드를 직접 실행하고 반환값을 받음
    // 실행 전후 처리, 반환값 변경, 예외 처리, 대상 실행 여부 결정까지 할 수 있어 가장 강력하며, 반드시 proceed 의 결과를 반환해야 호출한 쪽이 값을 받음
    // 아래는 Service 패키지의 모든 메서드의 실행 시간을 측정함
    @Around("execution(* com.example.demo.Domain.Common.Service.*.*(..))")
    public Object loggingAround(ProceedingJoinPoint pjp) throws Throwable {

        // 대상 실행 전 처리
        long start_time = System.currentTimeMillis();
        log.info("[AOP] AROUND BEFORE");

        // 대상 메서드 실행
        Object returnValue = pjp.proceed();
        log.info("타겟 함수 리턴 값: "+returnValue);

        // 대상 실행 후 처리
        log.info("[AOP] AROUND AFTER");
        long end_time = System.currentTimeMillis();
        log.info("[AOP] 소요시간: "+(end_time-start_time)+" ms");
        return returnValue;
    }
}
