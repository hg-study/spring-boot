package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 도서 Repository 테스트
// 쿼리 메서드 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;
    // t1 : save : id 가 있고 DB 에 없으면 insert
    @Test
    public void t1(){
        bookRepository.save(new Book(1L,"t1","p1","1111"));
    }
    // t2 : 쿼리 메서드 findByBookName
    @Test
    public void t2(){
        List<Book> list = bookRepository.findByBookName("t1");
        list.forEach(System.out::println);

    }
}
