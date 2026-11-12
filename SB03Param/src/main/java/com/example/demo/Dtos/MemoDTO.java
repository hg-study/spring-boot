package com.example.demo.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 메모 DTO
// 메모 입력 폼의 값을 담는 데이터 객체
// =======================================

// Lombok 으로 getter, setter, 생성자, 빌더를 만든 메모 데이터 객체
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoDTO {
    private String title;
    private String text;
}
