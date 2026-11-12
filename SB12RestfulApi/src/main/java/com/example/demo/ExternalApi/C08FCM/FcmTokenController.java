package com.example.demo.ExternalApi.C08FCM;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// =======================================
// FCM 토큰 등록
// 기기 토큰을 서버에 저장
// =======================================

// 브라우저가 발급받은 FCM 토큰을 서버에 등록하는 API
@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
@Slf4j
public class FcmTokenController {

    private final FcmTokenRepository fcmTokenRepository;

    @PostMapping("/token")
    public ResponseEntity<?> saveToken(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String token = payload.get("token");

        log.info("POST /api/fcm/token....." + username + " token = " + token);
        // 같은 토큰이 이미 있으면 저장하지 않음 (토큰은 unique)
        if (!fcmTokenRepository.existsByToken(token)) {
            fcmTokenRepository.save(FcmToken.builder()
                    .username(username)
                    .token(token)
                    .build());
        }

        return ResponseEntity.ok().build();
    }
}
