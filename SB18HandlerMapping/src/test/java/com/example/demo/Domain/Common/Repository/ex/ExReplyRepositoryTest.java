package com.example.demo.Domain.Common.Repository.ex;

import com.example.demo.Domain.Common.Entity.ex.ExBoard;
import com.example.demo.Domain.Common.Entity.ex.ExReply;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 댓글 Repository 테스트
// 댓글 저장 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class ExReplyRepositoryTest {

    @Autowired
    private ExReplyRepository exReplyRepository;
    @Autowired
    private ExBoardRepository exBoardRepository;
    // t1 : 게시글 1번과 2번에 댓글을 3개씩 저장(외래키 연결)
    @Test
    public void t1(){
        // ExBoard id=1 인 게시물 Reply
        ExBoard board1 = exBoardRepository.findById(1L).get();

        exReplyRepository.save(new ExReply(null,"board id 1 의 댓글1",board1));
        exReplyRepository.save(new ExReply(null,"board id 1 의 댓글2",board1));
        exReplyRepository.save(new ExReply(null,"board id 1 의 댓글3",board1));

        // ExBoard id=2 인 게시물 Reply
        ExBoard board2 = exBoardRepository.findById(2L).get();

        exReplyRepository.save(new ExReply(null,"board id 2 의 댓글1",board2));
        exReplyRepository.save(new ExReply(null,"board id 2 의 댓글2",board2));
        exReplyRepository.save(new ExReply(null,"board id 2 의 댓글3",board2));
    }
}
