package com.example.demo.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 사람 DTO
// 파라미터를 담는 데이터 객체
// =======================================

// Lombok 으로 getter, setter, 생성자, 빌더를 만든 사람 데이터 객체
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonDTO {
    private String name;
    private int age;
    private String addr;
}
