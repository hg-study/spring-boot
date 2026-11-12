package com.example.demo.ExternalApi.C06Portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

// =======================================
// 포트원 결제
// 포트원 결제와 본인인증 연동
// =======================================

// 포트원(구 아임포트) 결제와 본인인증 연동. 결제창과 본인인증창은 화면의 JavaScript SDK 가 열고, 서버는 결과를 포트원 서버에 다시 조회해 검증함
// 서버 호출 흐름: 1) 키로 액세스 토큰 발급(getToken) 2) 토큰을 Bearer 헤더에 담아 결제, 인증 내역 조회, 취소를 요청
// 키와 가맹점 식별 코드는 설정 파일(postone.*)에서 읽음
@Controller
@Slf4j
@RequestMapping("/Portone")
public class PortoneController {
    String HOST = "https://api.iamport.kr";

    @Value("${postone.apiKey}")
    String IMP_KEY;
    @Value("${postone.secretKey}")
    String IMP_SECRET;

    @Value("${postone.customerCode}")
    String IMP_CODE;
    @Value("${postone.payKey}")
    String PAYKEY;
    @Value("${postone.certificationKey}")
    String CARKEY;

    PortOneTokenResponse portOneTokenResponse;
    CertificationResponse certificationResponse;

    // 이 컨트롤러의 모든 요청에서 화면(Model)에 가맹점 코드와 키를 자동으로 추가함 (@ModelAttribute 가 붙은 메서드는 핸들러 실행 전에 먼저 호출됨)
    @ModelAttribute
    public void addKey(Model model) {
        model.addAttribute("impCode", IMP_CODE);
        model.addAttribute("payKey", PAYKEY);
        model.addAttribute("cerKey", CARKEY);
    }

    @GetMapping("/index")
    public void index(){
        log.info("GET /portone/index...");
    }

    // 포트원 API 를 부르려면 먼저 API 키와 시크릿으로 액세스 토큰을 발급받아야 함
    private void getToken(){
        log.info("getToken invoke..");
        // 요청 주소와 파라미터 준비
        String url = HOST + "/users/getToken";

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
//        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
//        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        //요청 바디(파라미터)
        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("imp_key",IMP_KEY);
        params.add("imp_secret",IMP_SECRET);

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<PortOneTokenResponse> response = restTemplate.exchange(url, HttpMethod.POST,entity,PortOneTokenResponse.class);
        System.out.println(response.getBody());
        this.portOneTokenResponse = response.getBody();
    }

    // 본인인증 결과 조회. imp_uid 는 포트원이 인증 건마다 부여하는 고유번호
    @GetMapping("/certifications/{imp_uid}")
    @ResponseBody
    public ResponseEntity<CertificationResponse> certification(@PathVariable String imp_uid){
        log.info("GET /Portone/certifications/{}",imp_uid);
        getToken();

        // 요청 주소와 파라미터 준비
        String url = HOST + "/certifications/"+imp_uid;

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+portOneTokenResponse.getResponse().getAccess_token());
        header.add("Content-Type","application/json");

        //요청 바디(파라미터)
        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<CertificationResponse> response = restTemplate.exchange(url, HttpMethod.GET,entity,CertificationResponse.class);
        System.out.println(response.getBody());

        certificationResponse = response.getBody();

        return  ResponseEntity.status(HttpStatus.OK).body(certificationResponse);

    }

    // 가맹점 주문번호(merchant_uid)로 결제 내역 조회
    @GetMapping("/payments/{merchant_uid}")
    public ResponseEntity<?> payments(@PathVariable String merchant_uid){
        //파라미터받기(생략)
        getToken();

        // 요청 주소와 파라미터 준비
        String url = HOST + "/payments?imp_uid[]=&merchant_uid[]="+merchant_uid;

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+portOneTokenResponse.getResponse().getAccess_token());
        header.add("Content-Type","application/json");

        //요청 바디(파라미터)
        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET,entity,String.class);
        System.out.println(response.getBody());

        return ResponseEntity.status(HttpStatus.OK).body(null);
    }

    // 결제 상태(all, paid, ready, failed, cancelled)별 결제 목록 조회
    @GetMapping("/payments/status/{payment_status}")
    @ResponseBody
    public void payments_all(@PathVariable String payment_status){
        getToken();

        if(payment_status == null) payment_status="all";

        log.info("GET /payments/status/{}",payment_status);
        // 요청 주소와 파라미터 준비
        String url = HOST + "/payments/status/"+payment_status;

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+portOneTokenResponse.getResponse().getAccess_token());
        header.add("Content-Type","application/json");

        //요청 바디(파라미터)
        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("page","1");
        params.add("limit","20");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET,entity,String.class);
        System.out.println(response.getBody());
    }

    // 결제 취소. 취소할 주문번호를 JSON 본문으로 보냄
    @GetMapping("/payments/cancel")
    @ResponseBody
    public void payments_cancel(){
        log.info("GET /paymenets/cancel..");
        getToken();

        // 요청 주소와 파라미터 준비
        String url = HOST + "/payments/cancel";

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+portOneTokenResponse.getResponse().getAccess_token());
        header.add("Content-Type","application/json");

        //요청 바디(파라미터)
//        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        JSONObject params = new JSONObject();
        params.put("merchant_uid","test_merchand1781501584623");   //or merchant_uid

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< JSONObject > entity = new HttpEntity(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);
        System.out.println(response.getBody());

    }

    // 응답 JSON 구조에 맞춘 클래스들
    //------------------------------------------
    @Data
    private static class TokenResponse{
        public String access_token;
        public int now;
        public int expired_at;
    }
    @Data
    private static class PortOneTokenResponse{
        public int code;
        public Object message;
        @JsonProperty("response")
        public TokenResponse response;
    }
    //-------------------------------------------
    @Data
    private static class CertResponse{
        public int birth;
        public String birthday;
        public boolean certified;
        public int certified_at;
        public boolean foreigner;
        public boolean foreigner_v2;
        public String gender;
        public String imp_uid;
        public String merchant_uid;
        public String name;
        public String origin;
        public String pg_provider;
        public String pg_tid;
        public String phone;
        public Object unique_in_site;
        public String unique_key;
    }
    @Data
    private static class CertificationResponse{
        public int code;
        public Object message;
        @JsonProperty("response")
        public CertResponse response;
    }

}
