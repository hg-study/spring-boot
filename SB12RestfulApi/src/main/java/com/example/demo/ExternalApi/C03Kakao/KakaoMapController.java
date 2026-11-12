package com.example.demo.ExternalApi.C03Kakao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// =======================================
// 카카오 지도
// 지도 화면
// =======================================

// 카카오 지도 화면. 지도는 화면의 JavaScript SDK 가 그리고, 서버는 화면만 열어 줌
@Controller
@Slf4j
public class KakaoMapController {

    @GetMapping("kakao/map")
    public void main(){
        log.info ("GET /kakao/map...");

    }
}
