package com.example.demo.Controller;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// =======================================
// RESTful 상품 컨트롤러
// HTTP 메서드(GET, POST, PUT, PATCH, DELETE)로 자원을 다루는 API
// =======================================

// RESTful API : 주소는 자원(/api/items)을 나타내고, 동작은 HTTP 메서드로 구분함
// 상태코드로 결과를 알림: 200 성공, 204 내용 없음(삭제 성공), 404 대상 없음
@RestController
@RequestMapping("/api/items")
@Slf4j
public class RestItemController {

    // DB 대신 메모리에 저장하는 테스트용 저장소. 여러 요청이 동시에 접근하므로 ConcurrentHashMap 을 사용
    private final Map<Long, ItemResponse> store = new ConcurrentHashMap<>();
    private long seq = 1L;

    // 목록 조회 + 간단한 검색. GET /api/items?q=keyword
    @GetMapping
    public ResponseEntity<List<ItemResponse>> list(@RequestParam(required = false) String q) {
        List<ItemResponse> all = new ArrayList<>(store.values());
        if (q != null && !q.isBlank()) {
            all.removeIf(i -> !i.getName().toLowerCase().contains(q.toLowerCase()));
        }
        return ResponseEntity.ok(all);
    }

    // 단건 조회. GET /api/items/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> get(@PathVariable Long id) {
        ItemResponse found = store.get(id);
        if (found == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(found);
    }

    // 생성. POST /api/items. @RequestBody 가 JSON 본문을 ItemRequest 로 변환
    @PostMapping
    public ResponseEntity<ItemResponse> create(@RequestBody ItemRequest req) {
        log.info("POST /api/items.... req : " + req);
        ItemResponse saved = ItemResponse.builder()
                .id(seq++)
                .name(req.getName())
                .price(req.getPrice())
                .build();
        store.put(saved.getId(), saved);
        return ResponseEntity.ok(saved);
    }

    // 전체 수정. PUT /api/items/{id}. 모든 필드를 새 값으로 교체
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> update(@PathVariable Long id, @RequestBody ItemRequest req) {
        ItemResponse found = store.get(id);
        if (found == null) return ResponseEntity.notFound().build();
        ItemResponse updated = ItemResponse.builder()
                .id(id)
                .name(req.getName())
                .price(req.getPrice())
                .build();
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    // 부분 수정. PATCH /api/items/{id}. 보낸 필드만 바꾸고 나머지는 유지
    @PatchMapping("/{id}")
    public ResponseEntity<ItemResponse> patch(@PathVariable Long id, @RequestBody Map<String, Object> patch) {
        ItemResponse found = store.get(id);
        if (found == null) return ResponseEntity.notFound().build();

        String name = found.getName();
        Integer price = found.getPrice();

        if (patch.containsKey("name") && patch.get("name") != null) {
            name = String.valueOf(patch.get("name"));
        }
        if (patch.containsKey("price") && patch.get("price") instanceof Number) {
            price = ((Number) patch.get("price")).intValue();
        }

        ItemResponse updated = ItemResponse.builder()
                .id(id)
                .name(name)
                .price(price)
                .build();
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    // 삭제. DELETE /api/items/{id}. 성공하면 본문 없이 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ItemResponse removed = store.remove(id);
        if (removed == null) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    // 요청 DTO와 응답 DTO를 나누면 받는 값(id 없음)과 돌려주는 값(id 있음)을 구분할 수 있음
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static class ItemRequest {
        private String name;
        private Integer price;
    }

    @Data
    @Builder
    private static class ItemResponse {
        private Long id;
        private String name;
        private Integer price;
    }
}
