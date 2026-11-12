package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import com.example.demo.Domain.Common.Dtos.PageDTO;

import java.util.Map;

// =======================================
// 메모 서비스 인터페이스
// 컨트롤러가 호출하는 메모 업무 기능의 목록
// =======================================

// 서비스 계층 : 컨트롤러와 DAO(Repository) 사이에서 업무 규칙과 트랜잭션을 담당함
// 인터페이스로 기능을 정의하면 구현을 바꿔도 컨트롤러 코드는 그대로 둘 수 있음
public interface MemoService {

    // 메모 등록
    boolean memoRegistration(MemoDTO memoDTO) throws Exception;

    // 메모 목록 (페이징 정보 포함)
    public Map<String,Object> getMemoList(PageDTO pageDTO) throws Exception;

    // 메모 한 건 조회
    MemoDTO getMemo(Long id) throws Exception;

    // 메모 수정
    boolean updateMemo(MemoDTO dto) throws Exception;

    // 메모 삭제
    boolean removeMemo(Long id) throws Exception;
}
