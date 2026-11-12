package com.example.demo.Domain.Common.Entity;

import com.example.demo.Domain.Common.Repository.BookRepository;
import com.example.demo.Domain.Common.Repository.LendRepository;
import com.example.demo.Domain.Common.Repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 대여 엔티티 테스트
// 관계 매핑과 조회 시점 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class LendTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private LendRepository lendRepository;

    // t1 : 회원과 도서를 찾아 대여 저장
    @Test
    public void t1(){
        //INSERT
        User user = userRepository.findById("user1").get();
        Book book = bookRepository.findById(1111L).get();
        Lend lend = Lend.builder()
                .user(user)
                .book(book)
                .build();
        lendRepository.save(lend);
    }
    // t2 : 회원 이름 또는 도서 이름으로 대여 내역 조회(JOIN FETCH)
    @Test
    public void t2(){
        //유저이름으로 대여 내역 조회
//        List<Lend> list = lendRepository.findAllLendsByUser("user1");
//        list.forEach(System.out::println);
        //도서이름으로 내역 내역 조회
        List<Lend> list = lendRepository.findAllLendsByBook("JAVA의정석");
        list.forEach(System.out::println);
    }

    @PersistenceContext
    private EntityManager em;

    @Test
    @Transactional
    public void t3(){
        em.flush();
        em.clear();
        System.out.println("1 start----------------");
        Lend lend = lendRepository.findById(1L).get();
        System.out.println("1 end----------------");

        System.out.println("2 start----------------");
        System.out.println(lend.getUser().getUsername());
        System.out.println("2 start----------------");

        System.out.println("3 start----------------");
        System.out.println(lend.getBook().getBookName());
        System.out.println("3 start----------------");

    }

}
