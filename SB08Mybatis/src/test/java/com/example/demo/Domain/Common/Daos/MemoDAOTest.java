package com.example.demo.Domain.Common.Daos;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.SQLException;

// =======================================
// 메모 DAO 테스트
// DAO 의 insert 가 DB 에 저장되는지 확인
// =======================================

@SpringBootTest
class MemoDAOTest {
    @Autowired
    private MemoDAO memoDAO;

    // id 와 createAt 은 DB 에서 정하므로 null 로 넘김
    @Test
    public void t1() throws SQLException {
        memoDAO.insert(new MemoDTO(null,"제목!","ex@ex.com","내용!",null));
    }
}
