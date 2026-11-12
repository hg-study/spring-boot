package com.example.demo.Controller;

import com.example.demo.Dtos.MemoDTO;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// =======================================
// 메모 컨트롤러
// 입력 값을 검증하고 오류 메시지를 화면에 전달
// =======================================

@Controller
@Slf4j
@RequestMapping("/memo")
public class MemoController {

    // @InitBinder : 이 컨트롤러가 파라미터를 객체로 바인딩하기 전에 실행되어 바인딩 규칙을 추가함
    // registerCustomEditor : customData 파라미터는 LocalDate 로 바꿀 때 아래 CustomDataEditor 를 사용하게 함
    @InitBinder
    public void dataBinder(WebDataBinder webDataBinder){
        log.info("MemoController's dataBinder...." + webDataBinder);
        webDataBinder.registerCustomEditor(LocalDate.class,"customData",new CustomDataEditor());
    }

    // customData 파라미터 바인딩용 변환기. 문자열 yyyy~MM~dd 를 LocalDate 로 바꿈
    private static class CustomDataEditor extends PropertyEditorSupport {

        // setAsText : 요청 파라미터의 문자열이 넘어오면 변환한 값을 setValue 로 지정함
        @Override
        public void setAsText(String text) throws IllegalArgumentException {
            log.info("CustomDataEditor's setASText: "+text);
            LocalDate date = null;
            if(text.isEmpty()) {
                // 빈 값이면 오늘 날짜로 바인딩
                date = LocalDate.now();
            }else {
                // yyyy~MM~dd 를 yyyy-MM-dd 로 바꾼 뒤 날짜로 변환
                text = text.replaceAll("~","-");
                date = LocalDate.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            }
            setValue(date);
        }
    }

    // 테스트 주소: http://localhost:8090/memo/add
    @GetMapping("/add")
    public void memoAdd(){
        log.info("GET /memo/add...");
    }

    // @Valid : MemoDTO 에 붙은 검증 어노테이션을 검사함
    // BindingResult : 검증 결과를 담는 객체. 반드시 검증 대상(@Valid 가 붙은 매개변수) 바로 뒤에 선언해야 함
    // BindingResult 가 없으면 검증에 실패했을 때 400 오류 페이지가 나옴
    @PostMapping("/add")
    public void memoAddPost(@Valid MemoDTO memoDTO, BindingResult result, Model model){
        // 1. 파라미터 받기
        log.info("POST /memo/add..."+memoDTO);
        log.info("BindingResult: "+result);
        // 2. 유효성 검증 : 오류가 있으면 필드 이름을 키, 메시지를 값으로 Model 에 담아 JSP 의 ${title} 위치에 출력함
        if(result.hasErrors()){
            for(FieldError error: result.getFieldErrors()){
                log.info("ERROR Field: "+error.getField()+" Error Message: "+error.getDefaultMessage());
                model.addAttribute(error.getField(),error.getDefaultMessage());
            }
        }
        // 3. 서비스 진행

        // 4. 뷰로 이동(+값)
    }
}
