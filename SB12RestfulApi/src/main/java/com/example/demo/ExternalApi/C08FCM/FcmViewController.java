package com.example.demo.ExternalApi.C08FCM;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// =======================================
// FCM 화면
// 발송 화면과 수신 화면
// =======================================

/*
 * FCM 발송/수신 데모 화면 라우팅
 *  send.html -> /api/fcm/send -> FcmService(Admin SDK) -> Firebase -> receive.html
 */
// 웹 푸시는 브라우저에서 Firebase JavaScript SDK 가 토큰을 발급받으므로, 화면에 Firebase 웹 앱 설정값(키, 프로젝트 ID 등)을 전달함. 값은 설정 파일(firebase.*)에서 읽음
@Controller
@Slf4j
public class FcmViewController {

    @Value("${firebase.apiKey}")
    private String API_KEY;

    @Value("${firebase.projectId}")
    private String PROJECT_ID;

    @Value("${firebase.projectNumber}")
    private String PROJECT_NUMBER;

    @Value("${firebase.appId}")
    private String APP_ID;

    @Value("${firebase.appidKey}")
    private String VAPID_KEY;

    // =========================================================================
    // [화면1] 발송 페이지 (제목/내용 입력 → /api/fcm/send 호출)
    //  - 접속: http://localhost:8080/fcm/send
    // =========================================================================
    @GetMapping("/fcm/send")
    public String send() {
        log.info("GET /fcm/send....");
        return "fcm/send";    // templates/fcm/send.html
    }

    // =========================================================================
    // [화면2] 수신 페이지 (기기 토큰 발급/등록 + 즉시 수신 + 종 배지 카운팅)
    //  - 접속: http://localhost:8080/fcm/receive
    // =========================================================================
    @GetMapping("/fcm/receive")
    public String receive(Model model) {
        log.info("GET /fcm/receive....");

        model.addAttribute("apiKey", API_KEY);
        model.addAttribute("projectId", PROJECT_ID);
        model.addAttribute("projectNumber", PROJECT_NUMBER);
        model.addAttribute("appId", APP_ID);
        model.addAttribute("appidKey", VAPID_KEY);

        return "fcm/receive"; // templates/fcm/receive.html
    }
}
