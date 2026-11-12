package com.example.demo.Domain.Common.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 대여 엔티티
// 회원과 도서를 연결하는 다대일 관계 매핑
// =======================================

// 대여 한 건은 회원 한 명(User)과 도서 한 권(Book)을 가리킴. 회원 한 명이 여러 번 대여하므로 Lend 입장에서 N:1 관계
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 누가 빌렸는지
    // @ManyToOne : 다대일 관계. fetch 는 연관 객체를 가져오는 시점. EAGER 는 Lend 를 조회할 때 바로 함께 조회, LAZY 는 실제로 사용할 때 조회
    // @JoinColumn : 외래키 컬럼 이름과 제약 조건. foreignKeyDefinition 으로 삭제, 수정이 연쇄되게(CASCADE) 지정
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name="username",
            foreignKey = @ForeignKey(
                    name="FK_LEND_USER",
                    foreignKeyDefinition = "FOREIGN KEY (username) REFERENCES user(username) ON DELETE CASCADE ON UPDATE CASCADE"
            )
    )
    private User user;

    // 어떤 도서인지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name="bookCode",
            foreignKey = @ForeignKey(
                    name="FK_LEND_BOOK",
                    foreignKeyDefinition = "FOREIGN KEY (book_code) REFERENCES book(book_code) ON DELETE CASCADE ON UPDATE CASCADE"
            )
    )
    private Book book;
}
