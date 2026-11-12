package com.example.demo.Controller.GlobalException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.FileNotFoundException;

// =======================================
// 전역 예외 처리기
// 모든 컨트롤러에서 발생한 예외를 한곳에서 처리
// =======================================

// @ControllerAdvice : 모든 컨트롤러에 적용되는 공통 설정 클래스. 안의 @ExceptionHandler 가 전체 컨트롤러의 예외를 처리함
// 같은 예외는 컨트롤러 지역 처리기가 먼저 처리하고, 없으면 여기서 처리함
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 구체적인 예외 타입 순서로 처리함
    @ExceptionHandler(FileNotFoundException.class)
    public String exceptionHandler_1(Exception e, Model model){
        log.error("[Global] ExceptionTestController ex1: "+e);
        model.addAttribute("e",e);
        return "global/error1";
    }

    @ExceptionHandler(ArithmeticException.class)
    public String exceptionHandler_2(Exception e, Model model){
        log.error("[Global] ExceptionTestController ex2: "+e);
        model.addAttribute("e",e);
        return "global/error2";
    }

    // Exception.class 는 위에서 처리하지 못한 모든 예외를 받는 마지막 처리기
    @ExceptionHandler(Exception.class)
    public String exceptionHandler_All(Exception e, Model model){
        log.error("[Global] etc exceptions: "+e);
        model.addAttribute("e",e);
        return "global/error3";
    }
}
