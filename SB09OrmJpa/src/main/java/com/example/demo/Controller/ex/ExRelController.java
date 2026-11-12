package com.example.demo.Controller.ex;

import com.example.demo.Domain.Common.Entity.ex.ExBoard;
import com.example.demo.Domain.Common.Entity.ex.ExReply;

import com.example.demo.Domain.Common.Repository.ex.ExBoardRepository;
import com.example.demo.Domain.Common.Repository.ex.ExReplyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// =======================================
// 게시글 댓글 컨트롤러
// 게시글(1)과 댓글(N) 관계 매핑 연습문제 화면
// =======================================

// 구조 : Controller -> Repository -> Entity (Service 계층 없이 Repository 를 직접 주입)
// 화면 : templates/exrel/board.html. 실행하면 ex_board, ex_reply 테이블과 board_id 외래키가 자동으로 만들어짐
// 확인 : http://localhost:8090/exrel/board 에서 게시글을 등록하고 "댓글보기"로 들어가 댓글을 등록
@Controller
@Slf4j
@RequestMapping("/exrel")
public class ExRelController {

    @Autowired
    private ExBoardRepository exBoardRepository;

    @Autowired
    private ExReplyRepository exReplyRepository;

    // 화면 : 게시글 전체를 boards 로 담고, boardId 가 있으면 그 게시글(board)과 댓글 목록(replies)도 담음
    @GetMapping("/board")
    public String page(@RequestParam(required = false) Long boardId, Model model) {
        log.info("GET /exrel... boardId=" + boardId);

        model.addAttribute("boards", exBoardRepository.findAll());

        if (boardId != null) {
            model.addAttribute("board", exBoardRepository.findById(boardId).orElse(null));
            model.addAttribute("replies", exReplyRepository.findByBoard_Id(boardId));
        }
        return "exrel/board";
    }

    // 게시글 등록 후 목록으로 redirect
    @PostMapping("/board")
    public String addBoard(@RequestParam String title,
                           @RequestParam String content,
                           RedirectAttributes redirectAttributes) {
        log.info("POST /exrel/board... title=" + title);

        exBoardRepository.save(ExBoard.builder().title(title).content(content).build());

        redirectAttributes.addFlashAttribute("msg", "게시글 등록!");
        return "redirect:/exrel/board";
    }

    // 댓글 등록 : 게시글 엔티티를 찾아 댓글에 연결해 저장(외래키 board_id)하고, 그 게시글 화면으로 redirect
    @PostMapping("/reply")
    public String addReply(@RequestParam Long boardId,
                           @RequestParam String content,
                           RedirectAttributes redirectAttributes) {
        log.info("POST /exrel/reply... boardId=" + boardId);
        ExBoard board = exBoardRepository.findById(boardId).orElseThrow();
        exReplyRepository.save(ExReply.builder().content(content).board(board).build());
        redirectAttributes.addFlashAttribute("msg", "댓글 등록!");
        return "redirect:/exrel/board?boardId=" + boardId;
    }
}
