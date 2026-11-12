package com.example.demo.Dtos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// =======================================
// DTO 테스트
// Lombok 이 만든 생성자와 빌더 확인
// =======================================

@SpringBootTest
class PersonDTOTest {

    // t1 : Lombok 이 만든 기본 생성자, 모든 필드 생성자, 빌더를 사용
    @Test
    public void t1(){
        PersonDTO dto = new PersonDTO();
        dto.setName("홍길동");
        dto.setAge(10);
        dto.setAddr("대구");
        System.out.println(dto);

        PersonDTO dto2 = new PersonDTO("남길동",22,"서울");
        System.out.println(dto2);

        // 빌더 : 원하는 값만 넣을 수 있고 넣지 않은 필드는 기본값(null, 0)
        PersonDTO dto3 = PersonDTO.builder()
                .name("서길동")
                .addr("울산")
                .build();
        System.out.println(dto3);
    }

    @Autowired
    private PersonDTO personDTO;

    // t2 : 스프링이 주입한 Bean 확인
    @Test
    public void t2(){
        System.out.println(personDTO);
    }

}
