package com.example.demo.ExternalApi.C01OpenData;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

// =======================================
// 공공데이터 돌발 상황
// 돌발 상황 정보 조회
// =======================================

// 대구 돌발 상황 정보 API 호출. 응답 형식이 정해지지 않았거나 확인만 할 때는 String 으로 받아 그대로 출력함
@RestController
@Slf4j
@RequestMapping("/Open/DgIncident")
public class OpenData03Controller {
    // 최종: http://localhost:8080/Open/DgIncident

    @Value("${data.serviceKey}")
    private String serviceKey;
    
    private String server= "https://apis.data.go.kr/6270000/service/rest/dgincident?";
    private String pageNo= "1";
    private String numOfRows= "10";

    @GetMapping
    public void t1(){
        //요청 파라미터 준비
        URI uri = UriComponentsBuilder.fromHttpUrl(server)
                .queryParam("serviceKey", serviceKey)  // 디코딩 키
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", numOfRows)
                .encode()                              // 한 번만 인코딩
                .build()
                .toUri();
        log.info("GET /Open/DgIncident..."+uri);

        //요청 헤더(x)

        //요청 바디(x)

        // RestTemplate : 스프링의 HTTP 클라이언트. exchange(주소, 메서드, 요청 정보, 응답 타입)로 외부 서버에 요청하고 응답을 객체로 변환함
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response =
                restTemplate.exchange(uri, HttpMethod.GET,null, String.class);

        //응답 변환 처리
        System.out.println(response.getBody());
    }

}
