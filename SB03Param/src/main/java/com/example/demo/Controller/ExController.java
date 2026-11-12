package com.example.demo.Controller;

import com.example.demo.Dtos.PersonDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// =======================================
// 파라미터 받기 연습문제
// 어노테이션별로 요청 값을 받아 콘솔에 출력
// =======================================

// 결과는 콘솔(log) 출력으로 확인. GET 은 브라우저 주소창, POST 는 curl 이나 Postman 으로 요청
@Controller
@Slf4j
@RequestMapping("/ex")
public class ExController {

    // EX01 : 단일 파라미터. GET /ex/ex01?keyword=spring
    @GetMapping("/ex01")
    public void ex01(@RequestParam String keyword){
        log.info("EX01 keyword : " + keyword);
    }

    // EX02 : 파라미터가 없으면 기본값 1. GET /ex/ex02, GET /ex/ex02?page=3
    // defaultValue 를 쓰면 required 는 자동으로 false 가 됨
    @GetMapping("/ex02")
    public void ex02(@RequestParam(defaultValue = "1") int page){
        log.info("EX02 page : " + page);
    }

    // EX03 : 파라미터 이름(user_name)과 변수 이름(name)이 다름. GET /ex/ex03?user_name=hong
    @GetMapping("/ex03")
    public void ex03(@RequestParam("user_name") String name){
        log.info("EX03 name : " + name);
    }

    // EX04 : 여러 개를 받고 age 는 문자열에서 int 로 자동 변환. GET /ex/ex04?name=hong&age=20
    @GetMapping("/ex04")
    public void ex04(@RequestParam String name, @RequestParam int age){
        log.info("EX04 name : " + name + ", age : " + age);
    }

    // EX05 : 어떤 파라미터가 올지 모를 때 Map 으로 전부 받음. GET /ex/ex05?a=1&b=2&c=3
    @GetMapping("/ex05")
    public void ex05(@RequestParam Map<String, Object> params){
        log.info("EX05 params : " + params);
    }

    // EX06 : 경로 변수 한 개. GET /ex/ex06/100
    @GetMapping("/ex06/{id}")
    public void ex06(@PathVariable int id){
        log.info("EX06 id : " + id);
    }

    // EX07 : 경로 변수 여러 개. GET /ex/ex07/book/100
    @GetMapping("/ex07/{category}/{id}")
    public void ex07(@PathVariable String category, @PathVariable int id){
        log.info("EX07 category : " + category + ", id : " + id);
    }

    // EX08 : DTO 로 한 번에 받기(커맨드 객체). GET /ex/ex08?name=hong&age=20&addr=seoul
    @GetMapping("/ex08")
    public void ex08(PersonDTO dto){
        log.info("EX08 dto : " + dto);
    }

    // EX09 : POST 로 전달된 form 파라미터. POST /ex/ex09 (본문 username=hong)
    // PowerShell 테스트 : curl -Method POST "http://localhost:8090/ex/ex09" -Body "username=hong"
    @PostMapping("/ex09")
    public void ex09(@RequestParam String username){
        log.info("EX09 username : " + username);
    }
}
