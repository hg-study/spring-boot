package com.example.demo.ExternalApi.C01OpenData;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;

// =======================================
// 공공데이터 버스
// 버스 실시간 도착 정보 조회
// =======================================

// 대구광역시 시내버스 노선정보: https://www.data.go.kr/data/15156114/fileData.do
// 노선ID: 3000649000
// 노선방면(버스 번호): 649
// bsNm반월당역: 7001001600

// 대구 버스 실시간 도착 정보 API 호출. 정류장 ID(bsId)와 노선 번호(routeNo)를 경로 변수로 받음
@RestController
@Slf4j
@RequestMapping("/Open/Bus")
public class OpenData02Controller {
    // 최종: http://localhost:8080/Open/Bus

    @Value("${data.serviceKey}")
    private String serviceKey;
    
    private String server= "https://apis.data.go.kr/6270000/dbmsapi02/getRealtime02";
    private String bsId = "7001001600";
    private String routeNo = "649";

    @GetMapping("/{bsId}/{routeNo}")
    public void get(
            @PathVariable(value = "bsId", required = false) String bsId,
            @PathVariable(value = "routeNo" , required = false) String routeNo
    ){
        //요청 파라미터 준비
        URI uri = UriComponentsBuilder.fromHttpUrl(server)
                .queryParam("serviceKey", serviceKey)  // 디코딩 키
                .queryParam("bsId", bsId)
                .queryParam("routeNo", routeNo)
                .encode()                              // 한 번만 인코딩
                .build()
                .toUri();
        log.info("GET /Open/Bus..."+uri);

        //요청 헤더(x)

        //요청 바디(x)

        // RestTemplate : 스프링의 HTTP 클라이언트. exchange(주소, 메서드, 요청 정보, 응답 타입)로 외부 서버에 요청하고 응답을 객체로 변환함
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Root> response =
                restTemplate.exchange(uri, HttpMethod.GET,null, Root.class);

        //응답 변환 처리
        System.out.println(response.getBody());
    }

    // 응답 JSON 구조에 맞춘 클래스들
    @Data
    private static class ArrList{
        public String routeId;
        public String routeNo;
        public String moveDir;
        public int bsGap;
        public String bsNm;
        public String vhcNo2;
        public String busTCd2;
        public String busTCd3;
        public String busAreaCd;
        public String arrState;
        public int prevBsGap;
        public int arrTime;
    }
    @Data
    private static class Body{
        public ArrayList<Item> items;
        public int totalCount;
    }
    @Data
    private static class Header{
        public boolean success;
        public String resultCode;
        public String resultMsg;
    }
    @Data
    private static class Item{
        public String routeNo;
        public ArrayList<ArrList> arrList;
    }
    @Data
    private static class Root{
        public Header header;
        public Body body;
    }
}
