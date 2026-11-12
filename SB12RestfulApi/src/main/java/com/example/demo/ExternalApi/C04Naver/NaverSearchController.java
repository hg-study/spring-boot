package com.example.demo.ExternalApi.C04Naver;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

// =======================================
// 네이버 검색
// 네이버 책 검색 API
// =======================================

// 네이버 검색 API(책 검색). 요청 헤더에 Client Id 와 Secret 을 담아 보내는 방식이며, 응답 JSON 을 가공하지 않고 그대로 돌려줌
@Controller
@Slf4j
@RequestMapping("/Naver/search")
public class NaverSearchController {

    @Value("${naver.clientId}")
    private String CLIENT_ID;

    @Value("${naver.clientSecret}")
    private String CLIENT_SECRET;

    @ResponseBody
    @GetMapping("/book/{keyword}")
    public String search(@PathVariable String keyword){
        log.info("GET /Naver.search...{}",keyword);

        // 요청 주소와 파라미터 준비
        String url = "https://openapi.naver.com/v1/search/book.json?query="+keyword;

        // 요청 헤더 : 네이버가 요구하는 인증 헤더 이름 두 개
        HttpHeaders header = new HttpHeaders();
        header.add("X-Naver-Client-Id",CLIENT_ID);
        header.add("X-Naver-Client-Secret",CLIENT_SECRET);

//        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
//        params.add("query",keyword);

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity<>(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET,entity,String.class);

        System.out.println(response.getBody());

        return response.getBody();
    }

}
