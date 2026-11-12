package com.example.demo.ExternalApi.C05Google;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// =======================================
// 구글 캘린더 화면
// FullCalendar 로 구글 캘린더 표시
// =======================================

// FullCalendar 화면으로 구글 캘린더 이벤트를 보여 줌. API 키와 캘린더 ID 를 화면에 전달하면 화면의 JavaScript 가 구글 캘린더 API 를 직접 호출함
// API 키는 브라우저에 노출되므로 구글 콘솔에서 사용할 도메인과 API 범위를 제한해야 함
@Controller
@Slf4j
@RequestMapping("/google/cal")
public class FullCalendarController {

    @Value("${google.apiKey}")
    private String API_KEY;

    @Value("${google.calendarId}")
    private String CALENDAR_ID;

    @GetMapping
    public String cal(Model model){

        model.addAttribute("googleCalendarApiKey", API_KEY);
        model.addAttribute("googleCalendarId", CALENDAR_ID);

        log.info("GET /google/cal...");
        return "/google/cal";
    }

}
