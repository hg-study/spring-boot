package com.example.demo.Domain.Common.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 사용자 엔티티
// 회원 정보 테이블
// =======================================

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
// 사용자 엔티티. role 에는 "ROLE_USER" 형식으로 저장
public class User {
    @Id
    private String username;
    private String password;
    private String role;
}
