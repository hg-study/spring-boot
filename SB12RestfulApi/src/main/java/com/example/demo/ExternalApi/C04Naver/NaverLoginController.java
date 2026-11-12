package com.example.demo.ExternalApi.C04Naver;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

// =======================================
// 네이버 로그인
// 네이버 OAuth2 로그인과 프로필 조회
// =======================================

// 네이버 로그인(OAuth2) 직접 구현. 흐름: /login 으로 네이버 인증 화면 이동 -> 사용자가 동의하면 /callback 으로 인가 코드를 받음 -> 코드로 토큰 요청 -> 토큰으로 프로필 요청
// 주의: 토큰과 프로필을 컨트롤러 필드에 저장하는데 컨트롤러는 모든 사용자가 공유하므로 실습용 코드임. 실제 서비스는 세션에 저장해야 함
@Controller
@Slf4j
@RequestMapping("/Naver")
public class NaverLoginController {

    @Value("${naver.clientId}")
    private String CLIENT_ID;

    @Value("${naver.clientSecret}")
    private String CLIENT_SECRET;

    private String CALLBACK_URL = "http://127.0.0.1:8080/Naver/callback";

    private NaverTokenResponse naverTokenResponse;
    private NaverProfileResponse naverProfileResponse;

    // 1) 네이버 로그인 화면으로 이동. state 는 요청 위조를 막기 위한 임의 문자열
    @GetMapping("/login")
    public String login(){
        log.info("GET /login....");
        return "redirect:https://nid.naver.com/oauth2.0/authorize?response_type=code&client_id="+CLIENT_ID+"&state=STATE_STRING&redirect_uri="+CALLBACK_URL;
    }

    // 2) 로그인 후 네이버가 인가 코드(code)를 붙여 호출하는 주소(CALLBACK_URL). 코드를 토큰으로 바꾸는 요청을 보냄
    @GetMapping("/callback")
    public String callback(String code, String state,String error , String error_description){
        log.info("GET /Naver/callback...{},{},{},{}" ,code,state,error,error_description);

        // 토큰 발급 API 요청 값 (form 형식)
        String url = "https://nid.naver.com/oauth2.0/token";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("grant_type","authorization_code");
        params.add("client_id",CLIENT_ID );
        params.add("client_secret",CLIENT_SECRET);
        params.add("code",code);
        params.add("state",state);

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<NaverTokenResponse> response = restTemplate.exchange(url, HttpMethod.POST,entity,NaverTokenResponse.class);

        this.naverTokenResponse = response.getBody();

        return "redirect:/Naver";
    }
    // 3) 받은 액세스 토큰을 Bearer 방식 헤더에 담아 사용자 프로필을 요청하고 화면에 전달
    @GetMapping
    public String main(Model model){
        log.info("GET /Naver...");

        // 요청 주소와 파라미터 준비
        String url = "https://openapi.naver.com/v1/nid/me";

//        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
//        params.add("","");
//        params.add("","");
//        params.add("","");
//        params.add("","");

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+naverTokenResponse.getAccess_token());

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<NaverProfileResponse> response = restTemplate.exchange(url, HttpMethod.POST,entity, NaverProfileResponse.class);
        System.out.println(response.getBody());
        this.naverProfileResponse = response.getBody();

        model.addAttribute("naverTokenResponse",naverTokenResponse);
        model.addAttribute("naverProfileResponse",naverProfileResponse);

        return "Naver/main";
    }

    // 네이버 로그아웃 주소로 이동
    @GetMapping("/logout")
    public String logout(){
        log.info("GET /Naver/logout");
        return "redirect:https://nid.naver.com/nidlogin.logout?returl=https://www.naver.com/";
    }

    // 응답 JSON 에 맞춘 클래스들
    @Data
    private static class NaverTokenResponse{
        public String access_token;
        public String refresh_token;
        public String token_type;
        public String expires_in;
    }

    @Data
    private static class Profile{
        public String id;
        public String nickname;
        public String email;
        public String name;
    }

    @Data
    private static class NaverProfileResponse{
        public String resultcode;
        public String message;
        @JsonProperty(value="response")
        public Profile profile;
    }

}
