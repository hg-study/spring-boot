package com.example.demo.Controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.FileNotFoundException;

// =======================================
// 예외 테스트 컨트롤러
// 일부러 예외를 발생시켜 전역 처리기가 받는지 확인
// =======================================

@Controller
@Slf4j
@RequestMapping("/except")
public class ExceptionTestController {

    // 지역 처리기. 주석을 풀면 이 컨트롤러에서 발생한 예외를 여기서 먼저 처리하고,
    // 주석으로 두면 전역 처리기(GlobalExceptionHandler)가 처리함
//    @ExceptionHandler(FileNotFoundException.class)
//    public String exceptionHandler_1(Exception e, Model model){
//        log.error("ExceptionTestController ex1: "+e);
//        model.addAttribute("e",e);
//        return "except/error1";
//    }
//
//    @ExceptionHandler(ArithmeticException.class)
//    public String exceptionHandler_2(Exception e, Model model){
//        log.error("ExceptionTestController ex2: "+e);
//        model.addAttribute("e",e);
//        return "except/error2";
//    }

    // FileNotFoundException 을 던짐. throws 로 예외를 메서드 밖으로 넘기면 스프링이 처리기를 찾음
    // http://localhost:8090/except/ex1
    @GetMapping("/ex1")
    public void ex1() throws FileNotFoundException {
        log.info("GET /except/ex1...");
        throw new FileNotFoundException("파일을 찾을 수 없습니다..");
    }

    // 두 번째 값(div)이 0 이면 ArithmeticException 이 발생함
    // http://localhost:8090/except/ex2/5/2, http://localhost:8090/except/ex2/5/0
    @GetMapping("/ex2/{num}/{div}")
    public String ex2(
            @PathVariable int num,
            @PathVariable int div,
            Model model
    ) throws ArithmeticException
    {
        log.info("GET /except/ex2...");
        model.addAttribute("result",(num/div));
        return "except/ex2";
    }
}
