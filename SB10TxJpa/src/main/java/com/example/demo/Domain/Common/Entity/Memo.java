package com.example.demo.Domain.Common.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// =======================================
// 메모 엔티티
// memo 테이블과 매핑되는 클래스
// =======================================

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="memo")
@Entity
public class Memo {
    // @GeneratedValue(IDENTITY) : 기본키를 DB 의 auto_increment 로 만듦. save 할 때 id 가 null 이면 insert
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 1024)
    private String title;
    @Column(length = 1024)
    private String text;
    @Column(length = 100, nullable = false)
    private String writer;
    @Column
    private LocalDateTime createAt;

}
