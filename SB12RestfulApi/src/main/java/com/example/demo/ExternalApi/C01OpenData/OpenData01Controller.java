package com.example.demo.ExternalApi.C01OpenData;

import lombok.Data;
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
import java.util.ArrayList;

// =======================================
// 공공데이터 날씨
// 기상청 초단기실황 조회
// =======================================

// 공공데이터포털(data.go.kr)의 기상청 초단기실황 API 호출. 서비스 키는 포털에서 발급받아 설정 파일(data.serviceKey)에 넣음
// 외부 API 호출 흐름: 요청 주소와 파라미터 만들기 -> 요청 헤더, 본문 준비 -> RestTemplate 으로 요청 -> 응답을 객체로 변환
@RestController
@Slf4j
@RequestMapping("/Open/Weather")
public class OpenData01Controller {

    // 최종: http://localhost:8080/Open/Weather

    // 공공데이터포털에서
    @Value("${data.serviceKey}")
    private String serviceKey;
    
    private String server= "https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getUltraSrtNcst?";
    private String pageNo="1";
    private String numOfRows="1000";
    private String dataType="JSON";
    private String base_date="20260609";
    private String base_time="1430";
    private String nx="89";
    private String ny="90";

    @GetMapping
    public void get() {
        // 요청 파라미터 : UriComponentsBuilder 로 쿼리 스트링을 붙이고 encode 로 한 번만 인코딩함
        URI uri = UriComponentsBuilder.fromHttpUrl(server)
                .queryParam("serviceKey",serviceKey)
                .queryParam("pageNo",pageNo)
                .queryParam("numOfRows",numOfRows)
                .queryParam("dataType",dataType)
                .queryParam("base_date",base_date)
                .queryParam("base_time",base_time)
                .queryParam("nx",nx)
                .queryParam("ny",ny)
                .encode()
                .build()
                .toUri();
        log.info("GET /Open/Weather...."+uri);

        // 요청 헤더(X)

        // 요청 바디(X)

        // RestTemplate : 스프링의 HTTP 클라이언트. exchange(주소, 메서드, 요청 정보, 응답 타입)로 외부 서버에 요청하고 응답을 객체로 변환함
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Root> response =
        restTemplate.exchange(uri, HttpMethod.GET, null, Root.class);

        // 응답 변환 처리
        System.out.println(response.getBody());

    }

    // ------------------------------------------
    // 응답 JSON 구조에 맞춘 클래스들. JSON 의 키 이름과 필드 이름이 같아야 자동으로 채워짐

    @Data
    private static class Body{
        public String dataType;
        public Items items;
        public int pageNo;
        public int numOfRows;
        public int totalCount;
    }

    @Data
    private static class Header{
        public String resultCode;
        public String resultMsg;
    }

    @Data
    private static class Item{
        public String baseDate;
        public String baseTime;
        public String category;
        public int nx;
        public int ny;
        public String obsrValue;
    }

    @Data
    private static class Items{
        public ArrayList<Item> item;
    }

    @Data
    private static class Response{
        public Header header;
        public Body body;
    }

    @Data
    private static class Root{
        public Response response;
    }

}
