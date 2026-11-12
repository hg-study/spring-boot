package com.example.demo.Controller;

import com.example.demo.Dtos.PersonDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

// =======================================
// 타임리프 테스트 컨트롤러
// 타임리프 화면에 여러 형태의 값을 전달
// =======================================

@Controller
@Slf4j
@RequestMapping("/th")
public class ThymeleafTestController {

    // 반환 타입이 void 이므로 요청 주소(/th/index)가 뷰 이름이 되어 templates/th/index.html 이 열림
    // 테스트 주소: http://localhost:8090/th/index?isAuth=true
    @GetMapping("/index")
    public void index(@RequestParam Boolean isAuth, Model model){
        log.info("GET /th/index..");

        // 기본 문자열
        model.addAttribute("name","HongGilDong");
        // DTO
        model.addAttribute("dto",new PersonDTO("남길동",55,"대구"));
        // List<DTO> : 반복문 출력용
        List<PersonDTO> list = new ArrayList<>();
        for(int i=0;i<10;i++){
            list.add(new PersonDTO("TEST"+i,i,""));
        }
        model.addAttribute("list",list);
        // 분기 처리용 값
        log.info("is auth ? "  + isAuth);
        model.addAttribute("isAuth",isAuth);
    }
}
