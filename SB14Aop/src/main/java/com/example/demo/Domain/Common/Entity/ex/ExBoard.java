package com.example.demo.Domain.Common.Entity.ex;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 게시글 엔티티
// 게시글(1) 쪽의 엔티티 매핑 (관계 매핑 연습문제)
// =======================================

// 게시글 한 개에 댓글(ExReply)이 여러 개 달리는 1:N 관계에서 1 쪽. 댓글 쪽(ExReply)이 외래키를 가짐
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="ex_board")
public class ExBoard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=200, nullable=false)
    private String title;

    @Column(length=2000)
    private String content;
}
