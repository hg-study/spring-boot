package com.example.demo.Controller;

import com.example.demo.Exceptions.MyBizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// =======================================
// 예외 처리 연습문제
// 지역 처리(@ExceptionHandler)와 전역 처리(@ControllerAdvice)를 확인
// =======================================

// 처리 우선순위 : 컨트롤러 안의 @ExceptionHandler(지역) > @ControllerAdvice(전역)
// 연동 화면은 ex/error.jsp, ex/ex03.jsp, ex/calc.jsp. 브라우저 주소창에 주소를 입력해 확인
@Controller
@Slf4j
@RequestMapping("/ex")
public class ExController {

    // EX01 : 10 을 0 으로 나눠 ArithmeticException 을 강제로 발생시킴
    // 아래 handleArithmetic 이 이 컨트롤러의 지역 처리기이므로 여기서 잡힘. 지역 처리기가 없으면 전역(GlobalExceptionHandler)이 처리
    // http://localhost:8090/ex/ex01
    @GetMapping("/ex01")
    public void ex01(Model model){
        log.info("GET /ex/ex01...");
        int result = 10 / 0;
        model.addAttribute("result", result);
    }

    // EX02 : 컨트롤러 지역 예외 처리. 이 컨트롤러에서 발생한 ArithmeticException 을 잡아 메시지를 Model 에 담고 ex/error.jsp 로 이동
    // @ExceptionHandler : 지정한 예외가 발생하면 일반 요청 대신 이 메서드가 실행됨. 매개변수로 발생한 예외 객체를 받음
    @ExceptionHandler(ArithmeticException.class)
    public String handleArithmetic(Exception e, Model model){
        model.addAttribute("errorMsg", e.getMessage());
        return "ex/error";
    }

    // EX03 : 숫자가 아닌 경로 변수를 변환하다 NumberFormatException 이 발생함
    // http://localhost:8090/ex/ex03/111, http://localhost:8090/ex/ex03/abc
    @GetMapping("/ex03/{num}")
    public String ex03(@PathVariable String num, Model model){
        log.info("GET /ex/ex03... num=" + num);
        int n = Integer.parseInt(num);
        model.addAttribute("Num", n);
        return "ex/ex03";
    }

    // 여러 예외 타입을 하나의 핸들러로 처리함. 배열로 예외 클래스를 나열
    @ExceptionHandler({NumberFormatException.class, NullPointerException.class})
    public String handleParse(Exception e, Model model){
        model.addAttribute("errorMsg", "숫자만 입력 가능합니다.");
        return "ex/error";
    }

    // EX04 : 사용자 정의 예외 MyBizException 을 던짐. 클래스의 @ResponseStatus 에 따라 HTTP 400 상태코드로 응답
    // http://localhost:8090/ex/ex04?id=0
    @GetMapping("/ex04")
    public void ex04(@RequestParam int id){
        log.info("GET /ex/ex04... id=" + id);
        if(id <= 0) throw new MyBizException("잘못된 ID 입니다");
    }

    // EX05 : 이 컨트롤러에 처리기가 없는 예외(IllegalStateException)를 던져 전역 처리기가 받게 함
    // http://localhost:8090/ex/ex05
    @GetMapping("/ex05")
    public void ex05(){
        log.info("GET /ex/ex05...");
        throw new IllegalStateException("전역에서 처리될 예외");
    }

    // EX06 : 나눗셈 폼. div 가 0 이면 ArithmeticException 이 발생해 EX02 의 처리기가 ex/error.jsp 를 보여 줌
    // 브라우저에서 http://localhost:8090/ex/calc 에 접속해 10 / 0 을 입력하고 [계산]을 누름
    // 반환 타입이 void 이므로 /WEB-INF/views/ex/calc.jsp 가 열림
    @GetMapping("/calc")
    public void calc_get(){
        log.info("GET /ex/calc... 입력 폼 표시");
    }

    @PostMapping("/calc")
    public String calc_post(@RequestParam int num, @RequestParam int div, Model model){
        log.info("POST /ex/calc... " + num + " / " + div);
        model.addAttribute("result", num / div);
        return "ex/calc";
    }
}
