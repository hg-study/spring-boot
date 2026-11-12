package com.example.demo.ExternalApi.C03Kakao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// =======================================
// 카카오 채널
// 채널 추가 화면
// =======================================

// 카카오톡 채널 추가 버튼 화면. 화면(templates/Kakao/channel.html)에서 카카오 JavaScript SDK 가 채널 추가 기능을 제공함
// 반환 타입이 void 이므로 요청 주소가 뷰 이름이 됨
@Controller
@Slf4j
@RequestMapping("/Kakao/channel")
public class KakaoChannelController {

    @GetMapping
    public void channel(){
        log.info("GET /Kakao/channel...");
    }
}
