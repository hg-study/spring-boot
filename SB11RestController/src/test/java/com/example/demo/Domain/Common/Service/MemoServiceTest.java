package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// =======================================
// 메모 서비스 테스트
// 서비스의 등록 기능이 DB 에 저장되는지 확인
// =======================================

@SpringBootTest
class MemoServiceTest {

    @Autowired
    private MemoServiceImpl memoServiceImpl;

    @Test
    public void t1() throws Exception {
        memoServiceImpl.memoRegistration(new MemoDTO(null,"tt","tt","tt",null));
    }
}
