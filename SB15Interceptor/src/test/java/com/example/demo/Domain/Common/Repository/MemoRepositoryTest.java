package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Memo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// 메모 Repository 테스트
// 기본 CRUD 와 페이징 확인
// =======================================

// 실행하려면 MySQL 에 testdb 가 있어야 함(sql/schema.sql 참고). 엔티티에 맞춰 테이블은 JPAConfig 의 hbm2ddl.auto 가 만듦
@SpringBootTest
class MemoRepositoryTest {

    @Autowired
    private MemoRepository memoRepository;

    // t1 : save : id 가 null 이면 insert 이고, 저장 후 객체에 id 가 채워짐(출력 전후 비교)
    @Test
    public void t1(){
        Memo memo = new Memo(null,"","text3","c@c.com", LocalDateTime.now());
        System.out.println(memo);
        memoRepository.save(memo);
        System.out.println(memo);
    }

    // t2 : save : id 가 이미 있으면 update
    @Test
    public void t2(){
        Memo memo = new Memo(1L,"","text!!!","a!!!@a.com", LocalDateTime.now());
        System.out.println(memo);
        memoRepository.save(memo);
        System.out.println(memo);
    }
    // t3 : deleteById
    @Test
    public void t3(){
        memoRepository.deleteById(1L);
    }

    // t4 : findById : 결과는 Optional
    @Test
    public void t4(){
        Optional<Memo> memoOp = memoRepository.findById(3L);
        if(memoOp.isPresent())
            System.out.println(memoOp.get());
    }

    // t5 : findAll
    @Test
    public void t5(){
        List<Memo> list = memoRepository.findAll();
        list.forEach(System.out::println);
    }

//    페이징 처리
    @BeforeEach
    public void post1000(){
        if(memoRepository.count()==0){
            for(int i=0;i<1000;i++){
                memoRepository.save(new Memo(null,"TITLE-"+i,"TEXT-"+i,"WRITER-"+i,LocalDateTime.now()));
            }
        }
    }
    //
    // t6 : 페이징 : 99번째 페이지(0부터)를 10건씩 조회하고 Page 가 제공하는 정보를 출력
    @Test
    public void t6()
    {
        System.out.println(memoRepository.count());

        Pageable pageable = PageRequest.of(99,10);
        Page<Memo> page =  memoRepository.findAll(pageable);
//
        System.out.println("현재 페이지 번호 : "+page.getNumber());
        System.out.println("한페이지에 표시할 건수 : "+page.getSize());
        System.out.println("총게시물 개수 : "+page.getTotalElements());
        System.out.println("총페이지 개수 : "+page.getTotalPages());
        System.out.println("첫번째 페이지인지 여부 : "+page.isFirst());
        System.out.println("다음페이지가 있는지 여부 : "+page.hasNext());
        System.out.println("이전페이지가 있는지 여부 : "+page.hasPrevious());
//
        List<Memo> list =  page.getContent();
        list.forEach(System.out::println);
        System.out.println("---");
        // 다음페이지로 이동
        Page<Memo> nextPage = memoRepository.findAll(page.nextPageable());
        // 이전페이지로 이동
        Page<Memo> previousPage = memoRepository.findAll(page.previousPageable());

    }

}
