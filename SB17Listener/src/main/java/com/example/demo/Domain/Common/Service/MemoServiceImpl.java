package com.example.demo.Domain.Common.Service;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import com.example.demo.Listener.MemoAddEvent;
import com.example.demo.Domain.Common.Dtos.PageBlock;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Entity.Memo;
import com.example.demo.Domain.Common.Repository.MemoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// =======================================
// 메모 서비스 구현
// Repository 를 호출하고 메서드마다 트랜잭션을 적용
// =======================================

// @Service : 서비스 계층 클래스를 Bean 으로 등록함
// @Transactional : 메서드가 시작될 때 트랜잭션을 열고, 정상 종료하면 commit, 예외가 나면 rollback 함
// rollbackFor : 기본은 RuntimeException 과 Error 에서만 rollback 이므로, 검사 예외(SQLException)에서도 rollback 하도록 지정함
// transactionManager : 사용할 트랜잭션 매니저 Bean 이름 (TxConfig 에서 등록한 이름)
@Service
public class MemoServiceImpl implements MemoService {

    @Autowired
    private MemoRepository memoRepository;

    // ApplicationEventPublisher : 이벤트를 발행하는 객체. publishEvent 로 발행하면 해당 이벤트의 리스너가 호출됨
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean memoRegistration(MemoDTO memoDTO) throws Exception{
        memoDTO.setCreateAt(LocalDateTime.now());
        // 메모 등록 이벤트 발행 (리스너가 등록 사실을 알림 받음)
        applicationEventPublisher.publishEvent(new MemoAddEvent(this,memoDTO));
        // DTO 를 엔티티로 바꿔 저장
        memoRepository.save(memoDTO.toEntity());
        return true;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public Map<String,Object> getMemoList(PageDTO pageDTO) throws Exception{

        Map<String,Object> returnValue = new HashMap<>();

        // 페이지 번호와 건수의 기본값 처리 (값이 없으면 첫 페이지, 10건)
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

        Pageable pageable = PageRequest.of(pageNo,amount, Sort.by("id").descending());
        Page<Memo> page =  memoRepository.findAll(pageable);
        PageBlock pageBlock = new PageBlock(pageDTO,page);
        List<Memo> list = page.getContent();

        // 여러 값을 Map 에 담아 컨트롤러로 돌려줌
        returnValue.put("page",page);
        returnValue.put("pageBlock",pageBlock);
        returnValue.put("list",list);

        return returnValue;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public MemoDTO getMemo(Long id) throws Exception {
        Optional<Memo> memoOptional = memoRepository.findById(id);
        if(memoOptional.isPresent()){
            return MemoDTO.from(memoOptional.get());
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean updateMemo(MemoDTO dto) throws Exception {
        memoRepository.save(dto.toEntity());
        return dto.getId()>0;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class,transactionManager = "jpaTransactionManager")
    public boolean removeMemo(Long id) throws Exception {
        memoRepository.deleteById(id);
        return true;
    }
}
