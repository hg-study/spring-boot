package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Entity.Memo;
import com.example.demo.Domain.Common.Repository.MemoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;

// =======================================
// 트랜잭션 테스트 서비스
// 트랜잭션이 없을 때와 있을 때, 예외가 나면 저장한 데이터가 남는지 비교
// =======================================

@Service
@Slf4j
public class TxTestService {

    @Autowired
    private MemoRepository memoRepository;

    // 트랜잭션이 없는 경우 : 저장을 세 번 한 뒤 예외가 나도 앞의 저장은 각각 이미 확정되어 세 건이 모두 남음
    public void addMemo() throws Exception{
        log.info("TxTestService's addMemo() invoke!!");
        Memo memo = Memo.builder()
                .id(null)
                .text("addMemoTx...")
                .writer("a@a.com")
                .createAt(LocalDateTime.now())
                .build();
        memoRepository.save(memo);
        // 저장하면 id 가 채워지므로 다시 새 행으로 저장하려면 id 를 null 로 되돌려야 함
        memo.setId(null);
        memoRepository.save(memo);
        memo.setId(null);
        memoRepository.save(memo);
        memo.setId(null);
        throw new SQLException();
    }

    // 트랜잭션이 있는 경우 : 세 번의 저장이 하나의 트랜잭션이라서 마지막에 예외가 나면 모두 rollback 되어 한 건도 남지 않음
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public void addMemoTx() throws Exception{
        log.info("TxTestService's addMemoTx() invoke!!");
        Memo memo = Memo.builder()
                .id(null)
                .text("addMemoTx...")
                .writer("a@a.com")
                .createAt(LocalDateTime.now())
                .build();
        memoRepository.save(memo);
        memo.setId(null);
        memoRepository.save(memo);
        memo.setId(null);
        memoRepository.save(memo);
        memo.setId(null);
        throw new SQLException();
    }
}
