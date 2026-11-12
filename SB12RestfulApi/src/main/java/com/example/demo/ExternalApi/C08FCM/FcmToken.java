package com.example.demo.ExternalApi.C08FCM;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// =======================================
// FCM 토큰 엔티티
// 기기 토큰 저장
// =======================================

// 기기별 FCM 토큰을 저장하는 엔티티. 브라우저가 알림 권한을 허용하면 발급되는 토큰으로, 이 토큰이 알림을 받을 주소 역할을 함
@Entity
@Table(name = "fcm_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FcmToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(length = 500, nullable = false, unique = true)
    private String token;

    private LocalDateTime registeredAt;

    // @PrePersist : 저장되기 직전에 자동 실행되어 등록 시각을 채움
    @PrePersist
    public void onCreate() {
        this.registeredAt = LocalDateTime.now();
    }
}
