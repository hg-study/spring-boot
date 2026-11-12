package com.example.demo.Domain.Common.Dtos;

import com.example.demo.Domain.Common.Entity.Memo;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// =======================================
// 메모 DTO
// tbl_memo 한 행과 입력 폼의 값을 담는 객체
// =======================================

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoDTO {

    private Long id;

    @NotBlank(message = "TITLE 는 필수 항목입니다.")
    private String title;

    @NotBlank(message = "WRITER 는 필수 항목입니다.")
    @Email(message="example@example.com 형식으로 입력하세요")
    private String writer;

    @NotBlank(message = "TEXT 는 필수 항목입니다.")
    private String text;

    private LocalDateTime createAt;

    // 변환 메서드 : 계층 사이에서 DTO 와 엔티티를 서로 바꿈. 엔티티를 화면에 그대로 노출하지 않고 DTO 로 전달하기 위함
    public Memo toEntity(){
        return Memo.builder()
                .title(this.title)
                .id(this.id)
                .writer(this.writer)
                .text(this.text)
                .createAt(this.createAt)
                .build();
    }

    // 정적 팩토리 메서드 : 엔티티로 DTO 를 만듦
    public static MemoDTO from(Memo memo){
        return MemoDTO.builder()
                .id(memo.getId())
                .title(memo.getTitle())
                .writer(memo.getWriter())
                .text(memo.getText())
                .createAt(memo.getCreateAt())
                .build();
    }
}
