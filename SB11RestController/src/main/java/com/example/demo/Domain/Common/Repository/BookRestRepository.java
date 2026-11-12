package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// =======================================
// 도서 REST Repository (연습문제)
// Book 엔티티의 기본 CRUD 와 페이징
// =======================================

// 기본 CRUD 와 페이징은 JpaRepository 가 제공하므로 본문은 비워 둠
@Repository
public interface BookRestRepository extends JpaRepository<Book, Long> {
}
