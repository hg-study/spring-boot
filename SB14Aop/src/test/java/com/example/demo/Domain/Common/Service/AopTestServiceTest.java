package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// =======================================
// AOP 테스트
// 서비스 메서드를 호출했을 때 Aspect 의 로그가 찍히는지 확인
// =======================================

@SpringBootTest
class AopTestServiceTest {

    @Autowired
    private AopTestService aopTestService;

    @Autowired
    private MemoService memoService;

    // run1 은 Before, After, Around 가 모두 적용되고, run2 는 Around 만 적용됨. 콘솔 로그 순서로 확인
    // MemoService 도 Service 패키지라서 Around 가 적용되어 실행 시간이 찍힘 (DB 가 필요함)
    @Test
    public void t1() throws Exception {
        aopTestService.run1("HELLO1");
        aopTestService.run2("HELLO2");
        memoService.memoRegistration( MemoDTO   .builder()
                                                .title("t1")
                                                .text("text1")
                                                .writer("a@a.com")
                                                .build()
        );
    }
}
