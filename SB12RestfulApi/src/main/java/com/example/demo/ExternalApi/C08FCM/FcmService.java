package com.example.demo.ExternalApi.C08FCM;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

// =======================================
// FCM 발송 서비스
// Admin SDK 로 푸시 알림 발송
// =======================================

// FCM(Firebase Cloud Messaging) : 구글이 제공하는 푸시 알림 서비스. 서버가 Firebase Admin SDK 로 기기 토큰에 알림 메시지를 보냄
@Service
public class FcmService {

    // 대상 기기 토큰에 제목과 내용을 담은 알림을 보내고 Firebase 가 돌려준 메시지 ID 를 반환함
    public String sendFcmMessage(String targetToken, String title, String body) throws FirebaseMessagingException {
        Message message = Message.builder()
                .setToken(targetToken)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .build();

        return FirebaseMessaging.getInstance().send(message);
    }
}
