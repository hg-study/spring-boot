package com.example.demo.Dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

// =======================================
// 메모 DTO
// 검증 어노테이션을 붙인 메모 입력 값
// =======================================

// 검증 어노테이션 : 컨트롤러에서 @Valid 를 붙여 받으면 이 제약을 검사하고, 어긋나면 message 가 오류 메시지가 됨
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoDTO {

    // @NotNull : null 불가. 숫자 타입은 값이 없으면 null 이므로 Long 같은 래퍼 클래스를 씀
    // @Min, @Max : 숫자의 최솟값과 최댓값
    @Min(value = 10, message = "ID는 10 이상 값부터 시작합니다.")
    @Max(value = 65535, message = "ID는 65535까지 입력할 수 있습니다.")
    @NotNull(message = "ID는 필수 항목입니다.")
    private Long id;

    // @NotBlank : null, 빈 문자열, 공백만 있는 문자열 모두 불가
    @NotBlank(message = "TITLE은 필수 항목입니다.")
    private String title;

    // @Email : 이메일 형식인지 검사
    @NotBlank(message = "WRITER는 필수 항목입니다.")
    @Email(message = "example.@example.com 형식으로 입력하세요.")
    private String writer;

    @NotBlank(message = "TEXT는 필수 항목입니다.")
    private String text;

    // @DateTimeFormat : 문자열을 날짜로 바꿀 때의 형식(datetime-local 입력 형식)
    // @Future : 현재보다 미래의 날짜만 허용
    @NotNull(message = "CREATE_AT는 필수 항목입니다.")
    @DateTimeFormat(pattern="yyyy-MM-dd'T'HH:mm")
    @Future(message = "오늘 이후 날짜를 입력하세요.")
    private LocalDateTime createAt;

    // 직접 만든 데이터 바인더(MemoController 의 @InitBinder)로 변환하는 값. yyyy~MM~dd 형식으로 입력
    private LocalDate customData;
}
