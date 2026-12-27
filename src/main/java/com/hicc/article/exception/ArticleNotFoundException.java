package com.hicc.article.exception;

// 요청한 기사가 데이터베이스에 존재하지 않을 때 발생하는 예외
public class ArticleNotFoundException extends RuntimeException {

    public ArticleNotFoundException() {
        super("해당 기사를 찾을 수 없습니다.");
    }
}