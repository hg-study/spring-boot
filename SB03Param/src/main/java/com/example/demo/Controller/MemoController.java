package com.example.demo.Controller;

import com.example.demo.Dtos.MemoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// =======================================
// 메모 컨트롤러
// 메모 입력 폼을 보여 주고 입력 값을 받음
// =======================================

@Controller
@Slf4j
@RequestMapping("/memo")
public class MemoController {

    // 반환 타입이 void 이면 요청 주소(/memo/add)가 뷰 이름이 되어 /WEB-INF/views/memo/add.jsp 가 열림
    // 테스트 주소: http://localhost:8090/memo/add
    @GetMapping("/add")
    public void memoAdd(){
        log.info("GET /memo/add...");
    }

    // 폼에서 POST 로 보낸 title, text 가 MemoDTO 의 같은 이름 필드에 채워짐
    @PostMapping("/add")
    public void memoAddPost(MemoDTO memoDTO){
        // 1. 파라미터 받기
        log.info("POST /memo/add..."+memoDTO);
        // 2. 유효성 검증 (04 단계에서 추가)

        // 3. 서비스 진행

        // 4. 뷰로 이동(+값)
    }
}
