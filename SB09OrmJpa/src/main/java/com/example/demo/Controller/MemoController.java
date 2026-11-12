package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import com.example.demo.Domain.Common.Dtos.PageBlock;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Entity.Memo;
import com.example.demo.Domain.Common.Repository.MemoRepository;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

// =======================================
// 메모 컨트롤러
// JPA Repository 로 메모의 등록, 목록(페이징), 수정, 삭제를 처리
// =======================================

@Controller
@Slf4j
@RequestMapping("/memo")
public class MemoController {

    // JpaRepository 를 상속한 인터페이스는 구현 없이 주입받아 바로 사용
    @Autowired
    private MemoRepository memoRepository;

    @ExceptionHandler
    public String SQLExceptionHandler(Exception e , Model model){
        log.error("MEMO SQLEXCEPTION.." + e);
        model.addAttribute("ex",e.getMessage());
        e.printStackTrace();
        return "memo/error";
    }

    @GetMapping("/add")
    public void memoAdd() {
        log.info("GET /memo/add...");
    }

    @PostMapping("/add")
    public String memoAddPost(@Valid MemoDTO memoDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        // 1. 파라미터 받기
        log.info("POST /memo/add..." + memoDTO);

        // 2. 유효성 검증
        if(bindingResult.hasErrors()){
            for(FieldError error  : bindingResult.getFieldErrors()){
                log.info("Error Field : "+error.getField()+" Error Message : "+error.getDefaultMessage());
                model.addAttribute(error.getField(),error.getDefaultMessage());
            }
            return "memo/add";
        }

        // 3. 서비스 실행 : DTO 를 엔티티로 바꿔 save. id 가 null 이면 insert 가 실행됨
        Memo memo = Memo.builder()
                .id(memoDTO.getId())
                .text(memoDTO.getText())
                .title(memoDTO.getTitle())
                .writer(memoDTO.getWriter())
                .createAt(LocalDateTime.now())
                .build();
        memoRepository.save(memo);

        // 4. 뷰로 이동(+값)
        redirectAttributes.addFlashAttribute("message","메모추가 성공!");
        return "redirect:/memo/list";
    }

    // 목록 : 페이징 처리. pageNo 는 0부터 시작하는 페이지 번호, amount 는 한 페이지에 보여 줄 건수
    @GetMapping("/list")
    public void list_get(PageDTO pageDTO, Model model) {
        log.info("GET /memo/list..."+pageDTO);

        // 서비스(+페이징 처리) : 값이 없으면 첫 페이지, 10건으로 정함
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

        // Pageable : 몇 번째 페이지를, 몇 건씩, 어떤 정렬로 가져올지 담은 객체. findAll(pageable) 에 넘기면 Page 로 돌려줌
        Pageable pageable = PageRequest.of(pageNo,amount, Sort.by("id").descending());
        Page<Memo> page =  memoRepository.findAll(pageable);
        // PageBlock : 화면 아래 페이지 번호 묶음(블럭), 이전/다음 버튼 정보를 계산
        PageBlock pageBlock = new PageBlock(pageDTO,page);
        log.info("pageBlock " + pageBlock);
        model.addAttribute("page",page);
        model.addAttribute("list",page.getContent());
        model.addAttribute("pageBlock",pageBlock);
    }

    // 수정 폼 : findById 는 결과가 없을 수 있어 Optional 로 돌려줌
    @GetMapping("/update")
    public void memo_update(Long id,Model model) {
        log.info("GET /memo/update...." + id);
        Optional<Memo> memoOp = memoRepository.findById(id);
        if(memoOp.isPresent())
            model.addAttribute("dto",memoOp.get());
    }

    // 수정 처리 : id 가 이미 있는 엔티티를 save 하면 update 가 실행됨
    @PostMapping("/update")
    public String memo_update_post(MemoDTO dto,Model model,RedirectAttributes redirectAttributes) {
        log.info("POST /memo/update...." + dto);
        Memo memo = Memo.builder()
                .id(dto.getId())
                .text(dto.getText())
                .title(dto.getTitle())
                .writer(dto.getWriter())
                .createAt(LocalDateTime.now())
                .build();
        memoRepository.save(memo);
        redirectAttributes.addFlashAttribute("message",dto.getId() + " 업데이트 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/delete")
    public String memo_delete(Long id,RedirectAttributes redirectAttributes) {
        log.info("GET /memo/delete...." + id);
        memoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message",id + " 삭제 성공!");
        return "redirect:/memo/list";
    }
}
