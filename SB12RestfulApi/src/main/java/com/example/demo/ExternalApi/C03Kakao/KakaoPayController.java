package com.example.demo.ExternalApi.C03Kakao;

import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

// =======================================
// 카카오페이
// 결제 준비 요청과 결과 주소
// =======================================

// 카카오페이 단건 결제 연동(테스트 상점 cid TC0ONETIME). 흐름: 결제 준비(ready) 요청 -> 응답의 결제 화면 주소로 이동 -> 사용자가 결제 -> 성공, 취소, 실패 주소로 돌아옴
// 서버 쪽 비밀 키는 설정 파일(kakaopay.secretkey)에서 읽음
@Controller
@Slf4j
@RequestMapping("/Kakao/pay")
public class KakaoPayController {

    @Value("${kakaopay.secretkey}")
    private String SECRET_KEY;

    @GetMapping
    @ResponseBody
    public void req(){
        log.info("GET /Kakao/pay...");

        // 결제 준비 API 주소
        String url = "https://open-api.kakaopay.com/online/v1/payment/ready";

        // 요청 헤더 : Authorization 에 "SECRET_KEY 발급받은키" 형식으로 인증 정보를 보내고, 본문이 JSON 임을 알림
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","SECRET_KEY "+SECRET_KEY);
        header.add("Content-Type","application/json");

        // 요청 본문 : 상점, 주문, 상품, 금액과 결과 화면으로 돌아올 주소들
        JSONObject params = new JSONObject();
        params.put("cid","TC0ONETIME");
        params.put("partner_order_id","shop_1111");
        params.put("partner_user_id","shop_1111_user1");
        params.put("item_name","초코파이");
        params.put("quantity","1");
        params.put("total_amount","2200");
        params.put("vat_amount","200");
        params.put("tax_free_amount","0");
        params.put("approval_url","http://127.0.0.1:8080/Kakao/pay/success");
        params.put("fail_url","http://127.0.0.1:8080/Kakao/pay/fail");
        params.put("cancel_url","http://127.0.0.1:8080/Kakao/pay/cancel");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< JSONObject > entity = new HttpEntity<>(params,header);

        // RestTemplate 으로 POST 요청. 응답에는 결제 고유번호(tid)와 결제 화면 주소가 들어 있음
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);

        System.out.println(response.getBody());
    }

    @GetMapping("/success")
    @ResponseBody
    public void success(){log.info("GET /Kakao.success... 결제 성공!");}

    @GetMapping("/cancel")
    @ResponseBody
    public void cancel(){log.info("GET /Kakao.cancel... 결제 취소..");}

    @GetMapping("/fail")
    @ResponseBody
    public void fail(){log.info("GET /Kakao.fail... 결제 실패!!!");}

}
