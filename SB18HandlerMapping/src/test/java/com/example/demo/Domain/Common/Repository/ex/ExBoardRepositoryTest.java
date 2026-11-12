package com.example.demo.Domain.Common.Repository.ex;

import com.example.demo.Domain.Common.Entity.ex.ExBoard;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 게시글 Repository 테스트
// 게시글 저장 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class ExBoardRepositoryTest {
    @Autowired
    private ExBoardRepository exBoardRepository;

    // t1 : 게시글 10건 저장
    @Test
    public void t1(){
        for(int i=1;i<=10;i++){
            exBoardRepository.save(new ExBoard(null,"title"+i,"content"+i));
        }
    }

}
