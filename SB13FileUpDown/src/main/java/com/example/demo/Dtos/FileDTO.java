package com.example.demo.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

// =======================================
// 파일 DTO
// 업로드 파일과 함께 보내는 일반 입력 값을 한 번에 담는 객체
// =======================================

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDTO {
    private long id;
    private String category;
    // 같은 이름(files)의 input 여러 개를 배열로 받음
    MultipartFile[] files;
}
