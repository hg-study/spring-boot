package com.example.demo.Controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// =======================================
// 홈 컨트롤러
// / 요청을 받아 index.jsp 를 보여 줌
// =======================================

// @Controller : 요청을 받아 뷰 이름을 반환하는 컨트롤러로 등록함
// @Slf4j : Lombok 이 log 객체를 만들어 줌
@Controller
@Slf4j
public class HomeController {

    // @GetMapping : GET 방식으로 해당 주소가 요청되면 이 메서드를 실행함
    @GetMapping("/")
    public String home() {
        // System.out.println 대신 log 를 사용하면 로그 레벨과 출력 형식을 설정으로 조절할 수 있음
        log.info("GET /");
        // 반환한 이름에 prefix, suffix 가 붙어 /WEB-INF/views/index.jsp 가 열림
        return "index";
    }
}
