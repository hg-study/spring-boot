package com.example.demo.ExternalApi.C02OpenWeatherMap;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// =======================================
// OpenWeatherMap 날씨
// 위도, 경도로 날씨를 조회
// =======================================

// OpenWeatherMap API 로 위도, 경도의 날씨를 조회. API 키(appid)는 사이트에서 발급받아 설정 파일에 넣음
// 화면은 동기 방식(서버가 HTML 을 만들어 응답) 또는 비동기 방식(화면은 따로, 서버는 JSON 만 응답)으로 사용할 수 있음
@Controller
@Slf4j
@RequestMapping("/OpenWeather")
public class OpenWeatherMapController {

    // 최종: http://localhost:8080/OpenWeather/위도/경도

    // 예: http://localhost:8080/OpenWeather/35.866152/128.593827
    // 이렇게 출력된다: {"coord":{"lon":128.5938,"lat":35.8662},"weather":[{"id":800,"main":"Clear","description":"clear sky","icon":"01d"}],"base":"stations","main":{"temp":297.75,"feels_like":297.34,"temp_min":297.75,"temp_max":297.75,"pressure":1009,"humidity":41,"sea_level":1009,"grnd_level":985},"visibility":10000,"wind":{"speed":2.09,"deg":278,"gust":4.64},"clouds":{"all":0},"dt":1781053264,"sys":{"country":"KR","sunrise":1781035739,"sunset":1781088071},"timezone":32400,"id":1835329,"name":"Daegu","cod":200}
    // json to java 사이트에서 convert: https://json2csharp.com/code-converters/json-to-pojo

    // 날씨 사이트: https://openweathermap.org/

    // https://api.openweathermap.org/data/2.5/weather?lat={lat}&lon={lon}&appid={API key}

    private String server = "https://api.openweathermap.org/data/2.5/weather?";

    @Value("${weathermap.appid}")
    private String appid;
    
    // 동기 요청 방식 : 스프링 부트가 화면(프론트)과 서버(백엔드)를 함께 제공
    @GetMapping("/index")
    public String page(){
        log.info("GET /OpenWeather...");
        return "OpenWeather/index";
    }

    // 비동기 요청 방식 : 화면과 서버가 분리된 구조. 화면의 JavaScript 가 호출하므로 @ResponseBody 와 CORS 허용이 필요함
    @ResponseBody
    @CrossOrigin(originPatterns = "*")
    @GetMapping("/{lat}/{lon}")
    public ResponseEntity<Map<String,Object>> t1(
            @PathVariable String lat,
            @PathVariable String lon
    ){
        Map<String,Object> responseData = new HashMap<>();

        log.info("GET /OepnWeather/{}/{}",lat,lon);
        URI uri = UriComponentsBuilder.fromHttpUrl(server)
                .queryParam("appid", appid)  // 디코딩 키
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .encode()                              // 한 번만 인코딩
                .build()
                .toUri();

        //요청 헤더(x)

        //요청 바디(x)

        // RestTemplate : 스프링의 HTTP 클라이언트. exchange(주소, 메서드, 요청 정보, 응답 타입)로 외부 서버에 요청하고 응답을 객체로 변환함
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Root> response =
                restTemplate.exchange(uri, HttpMethod.GET,null, Root.class);

        //응답 변환 처리
        System.out.println(response.getBody());

        responseData.put("weather",response.getBody().getWeather());
        responseData.put("main",response.getBody().getMain());
        responseData.put("wind",response.getBody().getWind());
        return ResponseEntity.status(HttpStatus.OK).body(responseData);

    }

        // 응답 JSON 을 자바 클래스로 바꾼 것 (JSON to POJO 변환 사이트로 만든 뒤 사용)

        @Data
        private static class Clouds{
            public int all;
        }

        @Data
        private static class Coord{
            public double lon;
            public double lat;
        }

        @Data
        private static class Main{
            public double temp;
            public double feels_like;
            public double temp_min;
            public double temp_max;
            public int pressure;
            public int humidity;
            public int sea_level;
            public int grnd_level;
        }

        @Data
        private static class Root{
            public Coord coord;
            public ArrayList<Weather> weather;
            public String base;
            public Main main;
            public int visibility;
            public Wind wind;
            public Clouds clouds;
            public int dt;
            public Sys sys;
            public int timezone;
            public int id;
            public String name;
            public int cod;
        }

        @Data
        private static class Sys{
            public String country;
            public int sunrise;
            public int sunset;
        }

        @Data
        private static class Weather{
            public int id;
            public String main;
            public String description;
            public String icon;
        }

        @Data
        private static class Wind{
            public double speed;
            public int deg;
            public double gust;
        }

}
