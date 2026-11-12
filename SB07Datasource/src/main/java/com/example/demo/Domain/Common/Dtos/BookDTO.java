package com.example.demo.Domain.Common.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 도서 DTO
// tbl_book(id, title, author, price) 한 행과 1:1 로 대응
// =======================================

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class BookDTO {
    private Long id;        // 도서 번호 (PK)
    private String title;   // 제목
    private String author;  // 저자
    private Integer price;  // 가격
}
