package com.example.demo.Controller;

import com.example.demo.Domain.Common.Daos.ExBookDAO;
import com.example.demo.Domain.Common.Dtos.BookDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// =======================================
// 도서 컨트롤러 (연습문제)
// Service 없이 컨트롤러가 DAO 를 직접 호출하는 CRUD
// =======================================

// 흐름 : ExBookController -> ExBookDAO(DataSource)
// 화면 : templates/exbook/list.html(목록, 삭제 버튼), add.html(등록 폼), update.html(수정 폼)
// 처리 후에는 redirect 로 목록에 보내고, 안내 메시지는 플래시 속성(message)으로 전달함
@Controller
@Slf4j
@RequestMapping("/exbook")
public class ExBookController {

    @Autowired
    private ExBookDAO exBookDao;

    // 목록 조회 : 전체 목록을 bookList 로 화면에 전달
    @GetMapping("/list")
    public String list(Model model) throws Exception {
        log.info("GET /exbook/list...");
        model.addAttribute("bookList", exBookDao.findAll());
        return "exbook/list";
    }

    // 등록 폼 : 빈 폼을 보여 주기만 함
    @GetMapping("/add")
    public String addForm() throws Exception {
        log.info("GET /exbook/add...");
        return "exbook/add";
    }

    // 등록 처리 : 폼 값을 BookDTO 로 받아 저장하고 목록으로 redirect
    @PostMapping("/add")
    public String add(BookDTO dto, RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /exbook/add... " + dto);
        boolean ok = exBookDao.insert(dto) > 0;
        if(ok) redirectAttributes.addFlashAttribute("message","도서등록완료!");
        return "redirect:/exbook/list";
    }

    // 수정 폼 : id 로 한 건을 조회해 폼에 채워서 보여 줌
    @GetMapping("/update")
    public String updateForm(@RequestParam Long id, Model model) throws Exception {
        log.info("GET /exbook/update... id=" + id);
        model.addAttribute("book", exBookDao.findById(id));
        return "exbook/update";
    }

    // 수정 처리
    @PostMapping("/update")
    public String update(BookDTO dto, RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /exbook/update... " + dto);
        boolean ok = exBookDao.update(dto) > 0;
        if(ok) redirectAttributes.addFlashAttribute("message","도서수정완료!");
        return "redirect:/exbook/list";
    }

    // 삭제 처리
    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /exbook/delete... id=" + id);
        boolean ok = exBookDao.delete(id) > 0;
        if(ok) redirectAttributes.addFlashAttribute("message","도서삭제완료!");
        return "redirect:/exbook/list";
    }
}
