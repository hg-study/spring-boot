package com.example.demo.Domain.Common.Dtos;

import com.example.demo.Domain.Common.Entity.Book;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 도서 REST DTO (연습문제)
// REST 요청과 응답에 쓰는 도서 데이터 객체
// =======================================

// 기존 Book 엔티티(bookCode, bookName, publisher, isbn)를 그대로 사용하고, 검증 어노테이션을 붙인 DTO 로 요청 값을 받음
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRestDTO {

    // bookCode 는 직접 입력하는 기본키(자동 증가가 아님)이므로 등록할 때 받아야 함
    @NotNull(message = "BOOKCODE 는 필수 항목입니다.")
    private Long bookCode;

    @NotBlank(message = "BOOKNAME 은 필수 항목입니다.")
    private String bookName;

    @NotBlank(message = "PUBLISHER 은 필수 항목입니다.")
    private String publisher;

    @NotBlank(message = "ISBN 은 필수 항목입니다.")
    private String isbn;

    // DTO -> 엔티티
    public Book toEntity() {
        return Book.builder()
                .bookCode(this.bookCode)
                .bookName(this.bookName)
                .publisher(this.publisher)
                .isbn(this.isbn)
                .build();
    }

    // 엔티티 -> DTO
    public static BookRestDTO from(Book book) {
        return BookRestDTO.builder()
                .bookCode(book.getBookCode())
                .bookName(book.getBookName())
                .publisher(book.getPublisher())
                .isbn(book.getIsbn())
                .build();
    }
}
