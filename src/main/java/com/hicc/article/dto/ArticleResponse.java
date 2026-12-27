package com.hicc.article.dto;

import com.hicc.article.entity.Article;
import com.hicc.article.entity.Category;

// 기사 하나의 정보를 반환하기 위한 응답 DTO
public record ArticleResponse(
        Long id,
        String title,
        String content,
        String author,
        Category category,
        String createdAt,
        String updatedAt
) {

    // from은 Entity 객체를 응답 DTO로 변환 : 데이터베이스에서 가져온 Article 객체를 ArticleResponse 객체로 변환
    public static ArticleResponse from(Article article) {

        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getAuthor(),
                article.getCategory(),
                article.getCreatedAt().toString(), //시간 필드는 toString()을 이용: API 명세에서 요구하는 ISO 8601 문자열로 표현
                article.getUpdatedAt().toString()
        );
    }
}