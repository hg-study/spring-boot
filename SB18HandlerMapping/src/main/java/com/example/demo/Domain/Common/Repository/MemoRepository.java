package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Memo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// =======================================
// 메모 Repository
// 기본 CRUD 와 페이징을 제공하는 Repository
// =======================================

@Repository
public interface MemoRepository  extends JpaRepository<Memo,Long> {
    // 기본 메서드만으로 CRUD 와 페이징(findAll(Pageable))을 쓸 수 있어 추가 선언이 없음
}
