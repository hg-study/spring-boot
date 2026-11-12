package com.example.demo.Domain.Common.Repository.ex;

import com.example.demo.Domain.Common.Entity.ex.ExBoard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// =======================================
// 게시글 Repository
// 게시글의 기본 CRUD (관계 매핑 연습문제)
// =======================================

@Repository
public interface ExBoardRepository extends JpaRepository<ExBoard, Long> {
}
