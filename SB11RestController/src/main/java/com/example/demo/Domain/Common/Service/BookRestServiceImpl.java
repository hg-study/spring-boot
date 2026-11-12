package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.BookRestDTO;
import com.example.demo.Domain.Common.Dtos.PageBlock;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Entity.Book;
import com.example.demo.Domain.Common.Repository.BookRestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// =======================================
// 도서 REST 서비스 구현 (연습문제)
// Repository 를 호출하고 메서드마다 트랜잭션을 적용
// =======================================

@Service
public class BookRestServiceImpl implements BookRestService {

    @Autowired
    private BookRestRepository bookRepository;

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean bookRegistration(BookRestDTO dto) throws Exception{
        bookRepository.save(dto.toEntity());
        return true;
    }

    // 목록 : pageNo, amount 가 없으면 0, 10 으로 정하고 bookCode 내림차순으로 조회
    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public Map<String,Object> getBookList(PageDTO pageDTO) throws Exception{
        Map<String,Object> returnValue = new HashMap<>();

        int pageNo = 0;
        int amount = 10;
        if(pageDTO.getPageNo()!=null)
            pageNo = pageDTO.getPageNo();
        else
            pageDTO.setPageNo(0);

        if(pageDTO.getAmount()!=null)
            amount = pageDTO.getAmount();
        else
            pageDTO.setAmount(10);

        Pageable pageable = PageRequest.of(pageNo, amount, Sort.by("bookCode").descending());
        Page<Book> page =  bookRepository.findAll(pageable);
        PageBlock pageBlock = new PageBlock(pageDTO,page);
        List<Book> list = page.getContent();

        returnValue.put("page",page);
        returnValue.put("pageBlock",pageBlock);
        returnValue.put("list",list);
        return returnValue;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public BookRestDTO getBook(Long id) throws Exception {
        Optional<Book> bookOptional = bookRepository.findById(id);
        if(bookOptional.isPresent()){
            return BookRestDTO.from(bookOptional.get());
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean updateBook(BookRestDTO dto) throws Exception {
        bookRepository.save(dto.toEntity());
        return dto.getBookCode()>0;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean removeBook(Long id) throws Exception {
        bookRepository.deleteById(id);
        return true;
    }
}
