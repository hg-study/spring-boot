package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Service.MemoService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

// =======================================
// 메모 컨트롤러
// Service 를 호출해 메모 등록, 목록, 수정, 삭제를 처리
// =======================================

// 컨트롤러는 요청과 응답만 처리하고, 업무와 트랜잭션은 서비스에 맡김: Controller -> Service -> Repository
@Controller
@Slf4j
@RequestMapping("/memo")
public class MemoController {

    // 구현 클래스가 아니라 인터페이스 타입으로 주입받음
    @Autowired
    private MemoService memoService;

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
    public String memoAddPost(@Valid MemoDTO memoDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) throws Exception {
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

        // 3. 서비스 실행
        boolean isRegistration = memoService.memoRegistration(memoDTO);

        // 4. 뷰로 이동(+값)
        if(isRegistration)
            redirectAttributes.addFlashAttribute("message","메모추가 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/list")
    public void list_get(PageDTO pageDTO, Model model) throws Exception {
        log.info("GET /memo/list..."+pageDTO);

        // 페이징 처리는 서비스가 하고, 결과(Map)에서 화면에 필요한 값을 꺼내 전달함
        Map<String,Object> r = memoService.getMemoList(pageDTO);

        model.addAttribute("page",r.get("page"));
        model.addAttribute("list",r.get("list"));
        model.addAttribute("pageBlock",r.get("pageBlock"));
    }

    @GetMapping("/update")
    public void memo_update(Long id,Model model) throws Exception {
        log.info("GET /memo/update...." + id);
        MemoDTO dto = memoService.getMemo(id);
        model.addAttribute("dto",dto);
    }

    @PostMapping("/update")
    public String memo_update_post(MemoDTO dto,Model model,RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /memo/update...." + dto);
        boolean isUpdated = memoService.updateMemo(dto);
        if(isUpdated)
            redirectAttributes.addFlashAttribute("message",dto.getId() + " 업데이트 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/delete")
    public String memo_delete(Long id,RedirectAttributes redirectAttributes) throws Exception {
        log.info("GET /memo/delete...." + id);
        boolean isRemoved = memoService.removeMemo(id);
        if(isRemoved)
            redirectAttributes.addFlashAttribute("message",id + " 삭제 성공!");
        return "redirect:/memo/list";
    }
}
