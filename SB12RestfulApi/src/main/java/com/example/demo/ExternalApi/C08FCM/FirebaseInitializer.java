package com.example.demo.ExternalApi.C08FCM;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import java.io.FileInputStream;
import java.io.IOException;

// =======================================
// Firebase 초기화
// Admin SDK 초기화
// =======================================

// 서버 시작 시 Firebase Admin SDK 를 초기화함. Firebase 콘솔에서 내려받은 서비스 계정 키 JSON(firebase-adminsdk.json)이 필요하며,
// 이 파일은 비밀 키라서 저장소에 올리지 않고 src/main/resources 에 직접 넣어야 함 (.gitignore 에 등록)
@Component
public class FirebaseInitializer {

    @PostConstruct
    public void initialize() throws IOException {
        FileInputStream serviceAccount =
                new FileInputStream("src/main/resources/firebase-adminsdk.json"); // 다운로드한 JSON 경로

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

        // 이미 초기화되어 있으면 다시 하지 않음
        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options);
        }
    }
}
