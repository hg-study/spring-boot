package com.example.demo.Domain.Common.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 도서 엔티티
// book 테이블과 매핑되는 클래스
// =======================================

// 엔티티(Entity) : DB 테이블과 매핑되는 클래스. 객체를 저장하면 JPA 가 SQL 을 만들어 실행함
// @Entity 클래스는 기본 생성자와 @Id(기본키)가 반드시 있어야 함
// @Table(name) : 매핑할 테이블 이름. 생략하면 클래스 이름이 테이블 이름이 됨
@Entity
@Table(name="book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {
    // @Id : 기본키. 직접 값을 넣는 방식
    @Id
    private Long bookCode;
    private String bookName;
    private String publisher;
    private String isbn;
}
