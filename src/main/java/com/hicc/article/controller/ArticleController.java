package com.hicc.article.controller;

import com.hicc.article.dto.ArticleRequest;
import com.hicc.article.dto.ArticleResponse;
import com.hicc.article.dto.ArticleListResponse;
import com.hicc.article.service.ArticleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// HTTP 요청과 응답을 담당하는 Controller
@RestController //@RestController : Spring에게 HTTP 요청을 처리하는 클래스라는 것을 알림
@RequestMapping("/api/articles")
// API의 공통 경로를 지정 -> 매번 /api/articles라는 경로를 반복해서 작성하지 않아도 됨
public class ArticleController {

    private final ArticleService articleService;

    // 생성자를 통한 Service 의존성 주입
    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    // 1. 기사 등록: POST /api/articles
    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
            @Valid @RequestBody ArticleRequest request) {
        //@RequestBody ArticleRequest request :클라이언트가 HTTP 요청 본문으로 전달한 JSON을 Java 객체로 변환
        //@Valid : DTO에 작성한 Validation 어노테이션을 실제 요청 처리 과정에서 적용

        ArticleResponse response =
                articleService.createArticle(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. 전체 기사 조회: GET /api/articles
    @GetMapping
    public ResponseEntity<ArticleListResponse> getAllArticles() {

        ArticleListResponse response =
                articleService.getAllArticles();

        return ResponseEntity.ok(response);
    }

    // 3. 개별 기사 조회: GET /api/articles/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getArticle(
            @PathVariable("id") @Positive Long id) {
        //@PathVariable : URL의 경로에서 값을 추출하여 메서드의 매개변수로 전달해.
        //@Positive는 과제 명세에 따라 ID가 양의 정수인지 검증하기 위해 추가
        //ResponseEntity는 HTTP 응답의 상태 코드, 헤더, 본문 등을 지정할 수 있는 클래스

        ArticleResponse response =
                articleService.getArticle(id);

        return ResponseEntity.ok(response);
    }

    // 4. 기사 수정: PUT /api/articles/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody ArticleRequest request) {

        ArticleResponse response =
                articleService.updateArticle(id, request);

        return ResponseEntity.ok(response);
        //기사 조회 및 수정 — 200 OK
    }

    // 5. 기사 삭제: DELETE /api/articles/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable("id") @Positive Long id) {

        articleService.deleteArticle(id);
        //삭제 성공 시 본문이 없어야 한다는 과제 명세를 만족하기 위함

        return ResponseEntity.noContent().build();
        //기사 삭제 — 204 No Content
    }
}