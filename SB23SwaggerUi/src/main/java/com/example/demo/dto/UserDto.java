package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Schema : Swagger 문서에 각 필드의 설명·예시값·필수여부를 표시한다.
 * jakarta.validation 애노테이션(@NotBlank 등)도 Swagger 문서에 제약조건으로 함께 노출된다.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "사용자 정보 DTO")
public class UserDto {

    @Schema(description = "사용자 ID (자동 생성)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "이름은 필수입니다.")
    @Schema(description = "사용자 이름", example = "홍길동", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @NotBlank(message = "이메일은 필수입니다.")
    @Schema(description = "이메일 주소", example = "hong@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Min(value = 0, message = "나이는 0 이상이어야 합니다.")
    @Schema(description = "나이", example = "30")
    private int age;
}
