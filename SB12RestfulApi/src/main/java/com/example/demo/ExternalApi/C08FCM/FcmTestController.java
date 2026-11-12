package com.example.demo.ExternalApi.C08FCM;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// =======================================
// FCM 테스트 컨트롤러
// 저장된 토큰에 테스트 알림 발송
// =======================================

// 저장된 모든 기기 토큰에 테스트 알림을 보내는 API
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fcm")
public class FcmTestController {

    private final FcmTokenRepository fcmTokenRepository;
    private final FcmService fcmService;

    @PostMapping("/test")
    public ResponseEntity<String> sendTestFcm() {
        List<FcmToken> tokens = fcmTokenRepository.findAll();

        for (FcmToken token : tokens) {
            String title = "테스트 알림";
            String body = "FCM 테스트 메시지입니다.";
            // 한 기기에서 실패해도 나머지에는 계속 보냄
            try {
                String response = fcmService.sendFcmMessage(token.getToken(), title, body);
                System.out.println("알림 전송 완료: " + response);
            } catch (Exception e) {
                System.out.println("알림 전송 실패: " + e.getMessage());
            }
        }

        return ResponseEntity.ok("테스트 FCM 알림 발송 완료");
    }

}
