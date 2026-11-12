package com.example.demo.ExternalApi.C08FCM;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// =======================================
// FCM 토큰 Repository
// 토큰 조회와 삭제
// =======================================

// 쿼리 메서드로 토큰 조회, 존재 확인, 삭제
public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    Optional<FcmToken> findByToken(String token);

    List<FcmToken> findByUsername(String username);

    boolean existsByToken(String token);

    void deleteByToken(String token);

}
