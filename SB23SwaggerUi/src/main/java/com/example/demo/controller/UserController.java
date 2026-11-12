package com.example.demo.controller;

import com.example.demo.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 사용자 CRUD REST API + Swagger 문서화 애노테이션 예제
 *
 *  - @Tag        : 컨트롤러(그룹) 단위 설명
 *  - @Operation  : 개별 API(메서드) 요약/설명
 *  - @ApiResponses / @ApiResponse : 응답 코드별 설명
 *  - @Parameter  : 파라미터 설명
 *
 * 데이터는 DB 대신 메모리(Map)에 저장한다 (실습용).
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@Tag(name = "User API", description = "사용자 관리 CRUD API")
public class UserController {

    private final Map<Long, UserDto> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public UserController() {
        // 초기 샘플 데이터
        create(new UserDto(null, "홍길동", "hong@example.com", 30));
        create(new UserDto(null, "김철수", "kim@example.com", 25));
    }

    @Operation(summary = "사용자 전체 조회", description = "등록된 모든 사용자 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public List<UserDto> findAll() {
        log.info("GET /api/users");
        return store.values().stream().toList();
    }

    @Operation(summary = "사용자 단건 조회", description = "ID 로 사용자 1명을 조회한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "해당 ID 의 사용자 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findOne(
            @Parameter(description = "사용자 ID", example = "1")
            @PathVariable Long id) {
        log.info("GET /api/users/{}", id);
        UserDto user = store.get(id);
        return (user != null) ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "사용자 등록", description = "새 사용자를 등록한다. (id 는 서버가 자동 생성)")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto dto) {
        long id = seq.incrementAndGet();
        dto.setId(id);
        store.put(id, dto);
        log.info("POST /api/users -> {}", dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @Operation(summary = "사용자 수정", description = "ID 로 기존 사용자 정보를 수정한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "수정 성공"),
            @ApiResponse(responseCode = "404", description = "해당 ID 의 사용자 없음")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(
            @Parameter(description = "사용자 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserDto dto) {
        log.info("PUT /api/users/{}", id);
        if (!store.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        dto.setId(id);
        store.put(id, dto);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "사용자 삭제", description = "ID 로 사용자를 삭제한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "삭제 성공"),
            @ApiResponse(responseCode = "404", description = "해당 ID 의 사용자 없음")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "사용자 ID", example = "1") @PathVariable Long id) {
        log.info("DELETE /api/users/{}", id);
        if (store.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}

