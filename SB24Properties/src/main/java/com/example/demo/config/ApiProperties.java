package com.example.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;


/**
 * @ConfigurationProperties : 접두사(prefix)가 같은 설정값들을 "객체 하나로 묶어서" 주입받는 방식.
 *
 *   app.api.key  → key 필드
 *   app.api.url  → url 필드
 *
 * @Value 로 하나씩 받는 것보다, 관련 설정이 많을 때 훨씬 깔끔하다.
 * (DemoApplication 의 @ConfigurationPropertiesScan 덕분에 자동 등록됨)
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.api")
public class ApiProperties {

    /** 외부 API 키 (프로파일별로 다른 값이 주입됨) */
    private String key;

    /** 외부 API 주소 */
    private String url;
}