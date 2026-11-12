package com.example.demo.Controller;

import com.example.demo.Dtos.ExUserDto;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// =======================================
// 유효성 검증 연습문제
// @Valid 와 BindingResult 로 검증 결과를 확인
// =======================================

// 검증 대상은 ExUserDto. 결과는 콘솔(log)과 화면(/ex/form)으로 확인
// POST 요청은 PowerShell 의 curl 로 보냄
@Controller
@Slf4j
@RequestMapping("/ex")
public class ExController {

    // EX01 : 검증 결과를 BindingResult 로 받고 오류 여부를 확인. 값이 올바르면 false
    // GET /ex/ex01?username=hong&age=20&email=hong@test.com&password=abcd1234
    @GetMapping("/ex01")
    public void ex01(@Valid ExUserDto dto, BindingResult bindingResult){
        log.info("EX01 오류 발생여부 : " + bindingResult.hasErrors());
    }

    // EX02 : 오류가 있으면 FieldError 를 하나씩 꺼내 필드 이름과 메시지를 출력. GET /ex/ex02
    @GetMapping("/ex02")
    public void ex02(@Valid ExUserDto dto, BindingResult bindingResult){
        if(bindingResult.hasErrors()){
            for(FieldError e : bindingResult.getFieldErrors()){
                log.info("EX02 field : " + e.getField() + ", message : " + e.getDefaultMessage());
            }
        }
    }

    // EX03 : 오류 메시지를 필드 이름을 키로 Model 에 담아 JSP 에서 ${username} 처럼 출력할 수 있게 함. GET /ex/ex03
    @GetMapping("/ex03")
    public void ex03(@Valid ExUserDto dto, BindingResult bindingResult, Model model){
        if(bindingResult.hasErrors()){
            for(FieldError e : bindingResult.getFieldErrors()){
                model.addAttribute(e.getField(), e.getDefaultMessage());
            }
        }
    }

    // EX04 : POST form 데이터를 검증하고 오류 개수를 확인. POST /ex/ex04
    // PowerShell : curl -Method POST "http://localhost:8090/ex/ex04" -Body "username=&age=5&email=bad&password=1"
    @PostMapping("/ex04")
    public void ex04(@Valid ExUserDto dto, BindingResult bindingResult){
        log.info("EX04 오류 개수 : " + bindingResult.getErrorCount());
    }

    // EX05 : 특정 필드의 오류만 확인. email 형식이 틀렸을 때 true
    // GET /ex/ex05?username=hong&age=20&email=bad-email&password=abcd1234
    @GetMapping("/ex05")
    public void ex05(@Valid ExUserDto dto, BindingResult bindingResult){
        log.info("EX05 email 오류 여부 : " + bindingResult.hasFieldErrors("email"));
        if(bindingResult.hasFieldErrors("email")){
            log.info("EX05 email 메시지 : " + bindingResult.getFieldError("email").getDefaultMessage());
        }
    }

    // EX06 : JSP 폼과 연동해 검증 메시지를 화면에 출력
    // 브라우저에서 http://localhost:8090/ex/form 에 접속해 값을 비우거나 잘못 입력하고 [가입]을 누르면 항목 옆에 메시지가 나옴
    // 반환 타입이 void 이므로 /WEB-INF/views/ex/form.jsp 가 열림
    @GetMapping("/form")
    public void form_get(){
        log.info("GET /ex/form... 입력 폼 표시");
    }

    @PostMapping("/form")
    public String form_post(@Valid ExUserDto dto, BindingResult bindingResult, Model model){
        log.info("POST /ex/form..." + dto);

        // 입력한 값이 폼에 다시 채워지도록 dto 를 Model 에 담음
        model.addAttribute("dto", dto);

        // 오류가 있으면 (필드 이름, 메시지)를 Model 에 담고 폼으로 되돌아감
        if(bindingResult.hasErrors()){
            for(FieldError e : bindingResult.getFieldErrors()){
                model.addAttribute(e.getField(), e.getDefaultMessage());
            }
            return "ex/form";
        }

        // 검증을 통과하면 완료 화면으로 이동
        return "ex/form_ok";
    }
}
