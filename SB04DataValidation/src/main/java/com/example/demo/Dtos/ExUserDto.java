package com.example.demo.Dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// =======================================
// 회원 가입 검증 DTO
// 연습문제에서 검증하는 입력 값
// =======================================

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ExUserDto {

    @NotBlank(message = "이름은 필수입니다.")
    private String username;

    @Min(value = 10, message = "10세 이상만 가입 가능합니다.")
    @Max(value = 120, message = "나이가 올바르지 않습니다.")
    private int age;

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    // @Size : 문자열 길이 범위
    @Size(min = 8,max = 20, message=  "비밀번호는 8~20자여야 합니다.")
    private String password;
}
