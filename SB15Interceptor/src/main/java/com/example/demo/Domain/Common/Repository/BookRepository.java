package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// =======================================
// 도서 Repository
// 메서드 이름으로 쿼리를 만드는 쿼리 메서드
// =======================================

// JpaRepository<엔티티, 기본키 타입> : save, findById, findAll, deleteById, count 같은 기본 CRUD 를 구현 없이 제공
// 쿼리 메서드 : findBy 필드이름 형태로 메서드 이름만 선언하면 JPA 가 메서드 이름을 분석해 SQL 을 만들어 줌
@Repository
public interface BookRepository extends JpaRepository<Book,Long> {
    // findBy 필드 : 정확히 일치. And, Or 로 조건을 연결, Contains 는 like '%값%'
    List<Book> findByBookName(String bookName);
    List<Book> findByPublisher(String publisher);
    List<Book> findByIsbn(String isbn);
    List<Book> findByBookNameAndPublisher(String bookName,String publisher);
    List<Book> findByBookNameContains(String keyword);

    // countBy : 개수 조회
    int countByBookName(String bookName);
    int countByBookNameContains(String bookName);
    // deleteBy : 조건에 맞는 행 삭제 (트랜잭션 안에서 실행해야 함)
    void deleteByBookName(String bookname);

    // 명명 규칙 참고 : 아래는 쿼리 메서드로 만들 수 있는 이름의 예시
//    // 책 이름으로 책 검색
//    List<Book> findByBookname(String bookname);
//    // 출판사로 책 검색
//    List<Book> findByPublisher(String publisher);
//    // ISBN으로 책 검색
//    Book findByIsbn(String isbn);
//    // 책 코드 범위로 책 검색
//    List<Book> findByBookcodeBetween(long start, long end);
//
//    // 책 이름이나 출판사로 책 검색
//    List<Book> findByBooknameOrPublisher(String bookname, String publisher);
//
//    // 책 이름이나 출판사로 책 검색, 정렬하여 가져오기
//    List<Book> findByBooknameOrPublisherOrderByBooknameAsc(String bookname, String publisher);
//
//    // 책 이름에 특정 문자열이 포함된 책 검색
//    List<Book> findByBooknameContaining(String keyword);
//
//    // 출판사가 특정 문자열로 시작하는 책 검색
//    List<Book> findByPublisherStartingWith(String prefix);
//
//    // 책 이름으로 책 개수 가져오기
//    int countByBookname(String bookname);
//
//    // 출판사로 책 개수 가져오기
//    int countByPublisher(String publisher);
//
//    // 책 이름으로 책 삭제
//    void deleteByBookname(String bookname);
}
