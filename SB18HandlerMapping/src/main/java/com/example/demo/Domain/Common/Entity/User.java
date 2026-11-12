package com.example.demo.Domain.Common.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 회원 엔티티
// user 테이블과 매핑되는 클래스
// =======================================

// 문자열을 기본키로 쓰는 엔티티. 이름 규칙에 따라 필드 이름 camelCase 는 컬럼 이름 snake_case 로 바뀜
@Entity
@Table(name="user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    // @Column : 컬럼 속성. length 문자열 길이(기본 255), nullable = false 이면 not null
    @Column(length=100)
    private String username;
    @Column(length = 255,nullable = false)
    private String password;
    @Column(length = 255)
    private String role;
}
