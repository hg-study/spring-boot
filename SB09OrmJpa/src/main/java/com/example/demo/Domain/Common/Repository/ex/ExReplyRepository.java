package com.example.demo.Domain.Common.Repository.ex;

import com.example.demo.Domain.Common.Entity.ex.ExReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// =======================================
// 댓글 Repository
// 게시글 id 로 댓글을 찾는 관계 쿼리 메서드
// =======================================

@Repository
public interface ExReplyRepository extends JpaRepository<ExReply, Long> {

    // 연관 객체의 필드는 언더스코어(_)로 이어서 board.id 를 뜻함. 특정 게시글에 달린 댓글 목록
    List<ExReply> findByBoard_Id(Long boardId);
}
