package com.example.demo.controller;

import com.example.demo.config.ApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 현재 어떤 프로파일이 활성화됐고, 어떤 설정값이 주입됐는지 눈으로 확인하는 컨트롤러.
 *
 * 설정값 읽는 두 가지 방법을 함께 보여준다.
 *   1) @Value("${키}")                 → 값 하나씩 주입
 *   2) @ConfigurationProperties 객체   → 묶음으로 주입 (ApiProperties)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ConfigController {

    // 방법 1) @Value 로 개별 값 주입
    @Value("${db.url}")
    private String dbUrl;

    @Value("${db.username}")
    private String dbUsername;

    @Value("${db.password}")
    private String dbPassword;

    // 방법 2) @ConfigurationProperties 로 묶음 주입
    private final ApiProperties apiProperties;

    // 현재 활성 프로파일 등 런타임 환경 정보
    private final Environment env;

    @GetMapping("/config")
    public Map<String, Object> config() {
        String[] activeProfiles = env.getActiveProfiles();
        log.info("GET /config  activeProfiles={}", (Object) activeProfiles);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("activeProfiles", activeProfiles);          // [dev] 또는 [prod]
        result.put("db.url", dbUrl);
        result.put("db.username", dbUsername);
        // ★ 비밀번호는 절대 그대로 노출하지 않고 마스킹해서 보여준다.
        result.put("db.password", mask(dbPassword));
        result.put("app.api.key", mask(apiProperties.getKey()));
        result.put("app.api.url", apiProperties.getUrl());
        return result;
    }

    /** 비밀값 마스킹: 앞 2글자만 남기고 나머지는 * 처리 */
    private String mask(String value) {
        if (value == null || value.isBlank()) {
            return "(없음)";
        }
        if (value.length() <= 2) {
            return "**";
        }
        return value.substring(0, 2) + "*".repeat(value.length() - 2);
    }
}