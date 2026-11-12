package com.example.demo.Domain.Common.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

// =======================================
// 페이지 DTO
// 페이징 요청 파라미터를 담는 객체
// =======================================

// pageNo 현재 페이지 번호(0부터), amount 한 페이지 건수, keyword 와 type 은 검색용
@Data
@AllArgsConstructor
public class PageDTO {
    private Integer pageNo;
    private Integer amount;
    private String keyword;
    private String type;

}
