package com.example.demo.Domain.Common.Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// =======================================
// 트랜잭션 테스트
// 예외가 났을 때 데이터가 남는지, rollback 되는지 DB 에서 확인
// =======================================

@SpringBootTest
class TxTestServiceTest {

    @Autowired
    private TxTestService txTestService;

    // 둘 중 하나씩 실행하고 DB 의 행 수를 확인함
    // addMemo : 예외가 나도 세 건이 남음, addMemoTx : rollback 되어 한 건도 남지 않음
    @Test
    public void t1() throws Exception{
        // txTestService.addMemo();
        txTestService.addMemoTx();
    }
}
