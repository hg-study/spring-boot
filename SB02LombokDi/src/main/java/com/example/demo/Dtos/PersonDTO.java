package com.example.demo.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

// =======================================
// 사람 DTO
// Lombok 어노테이션으로 getter, setter, 생성자, 빌더를 만든 데이터 객체
// =======================================

// Lombok : 어노테이션으로 getter, setter, 생성자 같은 반복 코드를 컴파일할 때 만들어 주는 라이브러리
// 확인 : IDE 의 구조 보기(Ctrl + F12)에서 생성된 메서드를 볼 수 있음
// @Getter, @Setter, @ToString 을 각각 붙이는 대신 @Data 하나로 한 번에 생성함. DTO 에 자주 씀
@Data
// 모든 필드를 받는 생성자 생성. 이것을 쓰면 기본 생성자는 자동으로 만들어지지 않음
@AllArgsConstructor
// 기본 생성자 생성. JPA 같은 프레임워크가 객체를 만들 때 필요하며 @Builder, @AllArgsConstructor 와 함께 씀
@NoArgsConstructor
// 빌더 패턴 생성. 필드 순서와 관계없이 원하는 값만 골라 넣을 수 있음
@Builder
// 스프링이 이 클래스의 객체(Bean)를 만들어 관리함. new 없이 주입받아 사용함
@Component
public class PersonDTO {
    private String name;
    private int age;
    private String addr;
}
