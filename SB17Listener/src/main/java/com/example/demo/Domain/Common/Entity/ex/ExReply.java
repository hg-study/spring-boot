package com.example.demo.Domain.Common.Entity.ex;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 댓글 엔티티
// 댓글(N) 쪽의 엔티티 매핑 (관계 매핑 연습문제)
// =======================================

// 여러 댓글이 하나의 게시글에 속하는 N:1 관계에서 N 쪽. ex_reply 테이블에 board_id 외래키 컬럼이 생김
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="ex_reply")
public class ExReply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=1000, nullable=false)
    private String content;

    // 관계 매핑 : 여러 댓글(N) -> 하나의 게시글(1). board 객체를 넣고 save 하면 board_id 에 게시글 id 가 저장됨
    @ManyToOne
    @JoinColumn(
            name="board_id",
            foreignKey = @ForeignKey(
                    name="FK_REPLY_BOARD",
                    foreignKeyDefinition = "FOREIGN KEY (board_id) REFERENCES ex_board(id) ON DELETE CASCADE ON UPDATE CASCADE"
            )
    )
    private ExBoard board;
}
