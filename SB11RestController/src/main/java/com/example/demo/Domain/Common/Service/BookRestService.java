package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.BookRestDTO;
import com.example.demo.Domain.Common.Dtos.PageDTO;

import java.util.Map;

// =======================================
// 도서 REST 서비스 (연습문제)
// 도서의 등록, 목록, 조회, 수정, 삭제 기능
// =======================================

public interface BookRestService {

    // 등록
    boolean bookRegistration(BookRestDTO dto) throws Exception;

    // 목록 (페이징)
    public Map<String,Object> getBookList(PageDTO pageDTO) throws Exception;

    // 단건 조회
    BookRestDTO getBook(Long bookCode) throws Exception;

    // 수정
    boolean updateBook(BookRestDTO dto) throws Exception;

    // 삭제
    boolean removeBook(Long bookCode) throws Exception;
}
