package com.hicc.article.dto;

import java.util.List;

// 전체 기사 목록 조회를 위한 응답 DTO
// 단순히 기사 배열만 반환하는 것이 아니라, 기사 목록과 전체 기사 수를 함께 반환
public record ArticleListResponse(
        List<ArticleResponse> articles,
        int total
) {
}