package com.hicc.article.exception;

// 과제 명세에서 요구하는 오류 응답 데이터 구조
//정상적인 기사 데이터가 아니라 오류 정보를 전달하는 객체
public record ErrorResponse(
        String error,
        String message
) {
}