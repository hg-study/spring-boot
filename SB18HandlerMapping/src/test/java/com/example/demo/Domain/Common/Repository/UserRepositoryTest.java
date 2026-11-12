package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.User;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 회원 Repository 테스트
// JPQL 쿼리 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;
    // t1 : JPQL 쿼리 메서드. 아래 주석은 다른 파라미터 바인딩 방식의 호출 예시
    @Test
    public void t1(){
        List<User> list =
        userRepository.selectAllByRole("ROLE_USER");
        list.forEach(System.out::println);

//      List<User> list = userRepository.selectAllByRoleAndPwd("ROLE_USER","1111");
//      list.forEach(System.out::println);

//      List<User> list = userRepository.selectAllByRole_2("ROLE_ADMIN");
//      list.forEach(System.out::println);

//        List<User> list = userRepository.selectAllLikeUsername("e");
//        list.forEach(System.out::println);

    }

}
