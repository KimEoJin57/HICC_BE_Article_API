package com.hicc.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.CodePointLength;

// 기사 등록 및 수정 요청 데이터를 전달하는 DTO
public record ArticleRequest(

        // 기사 제목: 필수, 1~100자
        @NotBlank
        @CodePointLength(min = 1, max = 100)
        String title,

        // 기사 본문: 필수, 1~5000자
        @NotBlank
        @CodePointLength(min = 1, max = 5000)
        String content,

        // 기사 작성자: 필수, 1~30자
        @NotBlank
        @CodePointLength(min = 1, max = 30)
        String author,

        // 기사 분류: 필수, 지정된 세 문자열만 허용
        @NotBlank
        @Pattern(regexp = "TECH|SOCIETY|CULTURE")
        String category
) {
}

// Validation 어노테이션
// @NotNull          NULL 금지
// @NotEmpty         NULL과 빈 문자열 금지
// @NotBlank         NULL, 빈 문자열, 공백만 있는 문자열 금지
// @Size             길이 또는 크기 제한
// @CodePointLength  유니코드 코드 포인트 기준 문자열 길이 제한
// @Pattern          정규표현식을 이용한 문자열 검증