package com.example.demo.Controller;

import com.example.demo.Domain.Common.Daos.MemoDAO;
import com.example.demo.Domain.Common.Dtos.MemoDTO;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;

// =======================================
// 메모 컨트롤러
// 메모의 등록, 목록, 수정, 삭제를 DAO 로 처리
// =======================================

@Controller
@Slf4j
@RequestMapping("/memo")
public class MemoController {

    @Autowired
    private MemoDAO memoDAO;

    // 이 컨트롤러에서 발생한 예외(DB 오류 등)를 처리해 memo/error 화면으로 보냄
    @ExceptionHandler
    public String SQLExceptionHandler(Exception e , Model model){
        log.error("MEMO SQLEXCEPTION.." + e);
        model.addAttribute("ex",e.getMessage());
        e.printStackTrace();
        return "memo/error";
    }

    // 등록 폼. 반환 타입이 void 이므로 templates/memo/add.html 이 열림
    @GetMapping("/add")
    public void memoAdd() {
        log.info("GET /memo/add...");
    }

    @PostMapping("/add")
    public String memoAddPost(@Valid MemoDTO memoDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) throws SQLException {
        // 1. 파라미터 받기
        log.info("POST /memo/add..." + memoDTO);

        // 2. 유효성 검증 : 오류가 있으면 메시지를 담아 폼으로 되돌아감
        if(bindingResult.hasErrors()){
            for(FieldError error  : bindingResult.getFieldErrors()){
                log.info("Error Field : "+error.getField()+" Error Message : "+error.getDefaultMessage());
                model.addAttribute(error.getField(),error.getDefaultMessage());
            }
            return "memo/add";
        }

        // 3. 서비스 실행 : DAO 로 저장
        int result = memoDAO.insert(memoDTO);

        // 4. 뷰로 이동(+값) : 저장 후에는 redirect 로 목록으로 보내 새로고침해도 다시 저장되지 않게 함
        if(result>0)
            redirectAttributes.addFlashAttribute("message","메모추가 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/list")
    public void list_get(Model model) throws SQLException {
        log.info("GET /memo/list...");
        model.addAttribute("list",memoDAO.selectAll());
    }

    // 수정 폼 : id 로 조회한 메모를 화면에 채움
    @GetMapping("/update")
    public void memo_update(Long id,Model model) throws SQLException {
        log.info("GET /memo/update...." + id);
        MemoDTO memoDTO = memoDAO.selectOne(id);
        if(memoDTO!=null)
            model.addAttribute("dto",memoDTO);
    }

    @PostMapping("/update")
    public String memo_update_post(MemoDTO dto,Model model,RedirectAttributes redirectAttributes) throws SQLException {
        log.info("POST /memo/update...." + dto);
        // 1 파라미터
        // 2 유효성
        // 3 서비스(수정)
        int result = memoDAO.update(dto);
        // 4 뷰로 이동(+값 , +메시지)
        if(result>0) {
            redirectAttributes.addFlashAttribute("message",dto.getId() + " 업데이트 성공!");
        }else
            redirectAttributes.addFlashAttribute("message",dto.getId() + " 업데이트 실패!");
        return "redirect:/memo/list";
    }

    @GetMapping("/delete")
    public String memo_delete(Long id,RedirectAttributes redirectAttributes) throws SQLException {
        log.info("GET /memo/delete...." + id);
        int result = memoDAO.delete(id);
        if(result>0)
            redirectAttributes.addFlashAttribute("message",id + " 삭제 성공!");
        else
            redirectAttributes.addFlashAttribute("message",id + " 삭제 실패!");
        return "redirect:/memo/list";
    }
}
