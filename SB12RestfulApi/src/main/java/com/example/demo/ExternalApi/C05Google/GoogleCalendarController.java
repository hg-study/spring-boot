package com.example.demo.ExternalApi.C05Google;

import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

// =======================================
// 구글 캘린더
// 이벤트 추가 API 호출
// =======================================

// 구글 캘린더 API 로 이벤트를 추가함. 로그인(GoogleLoginController)에서 받은 액세스 토큰을 Bearer 헤더에 담아 호출함
@Controller
@Slf4j
@RequestMapping("/google/cal")
public class GoogleCalendarController {

    @Value("${google.calendarId}")
    public String CALENDAR_ID;

    // 이벤트 추가
    /**
     * 이벤트 추가 (cal.html 모달 폼 POST: date / title / desc)
     *    DOC: https://developers.google.com/calendar/api/v3/reference/events/insert
     *    ENDPOINT: POST https://www.googleapis.com/calendar/v3/calendars/{calendarId}/events
     *    ※ 종일(all-day) 일정은 end.date 가 "배타적(exclusive)" → 시작일 +1 일.
     */

    @PostMapping
    public void post(

        @RequestParam("start") LocalDateTime start,
        @RequestParam("end") LocalDateTime end,
        @RequestParam("summary") String summary,
        @RequestParam("description") String description
    ){
        log.info("POST /google/cal...{},{},{},{}",start,end,summary,description);

        // 요청 주소와 파라미터 준비
        String url = "https://www.googleapis.com/calendar/v3/calendars/"+CALENDAR_ID+"/events";

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+GoogleLoginController.googleTokenResponse.getAccess_token());
        header.add("Content-Type","application/json");

        JSONObject startJSON = new JSONObject();
        startJSON.put("date",start.toLocalDate().toString());
        JSONObject endJSON = new JSONObject();
        endJSON.put("date",end.toLocalDate().toString());

        JSONObject events = new JSONObject();
        events.put("summary",summary);
        events.put("description",description);
        events.put("start",startJSON);
        events.put("end",endJSON);

        System.out.println(events);

//     MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
//        params.add("","");
        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< JSONObject > entity = new HttpEntity<>(events,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);
        System.out.println("RESPONSE: " + response.getBody());
    }

    // 이벤트 삭제와 목록 조회는 아래 문서를 참고해 같은 방식으로 구현할 수 있음
    // 삭제
    /**
     * 이벤트 삭제
     *    DOC: https://developers.google.com/calendar/api/v3/reference/events/delete
     *    ENDPOINT: DELETE https://www.googleapis.com/calendar/v3/calendars/{calendarId}/events/{eventId}
     */

    // 목록 조회
    /**
     * 이벤트 목록 조회 (JSON 그대로 반환 - 확인용)
     *    DOC: https://developers.google.com/calendar/api/v3/reference/events/list
     *    ENDPOINT: GET https://www.googleapis.com/calendar/v3/calendars/{calendarId}/events
     */

}
