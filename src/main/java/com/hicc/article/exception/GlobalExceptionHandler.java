package com.hicc.article.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Controller에서 발생한 예외를 공통으로 처리하는 클래스
//@RestControllerAdvice : 여러 Controller에서 발생한 예외를 한 곳에서 공통으로 처리할 수 있도록 함. Controller마다 try-catch를 반복작성 불필요
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 존재하지 않는 기사: 404 Not Found
    @ExceptionHandler(ArticleNotFoundException.class)
    //@ExceptionHandler: 지정한 종류의 예외가 발생하면 바로 아래 메서드가 처리하도록 연결해 주는 어노테이션이야.
    public ResponseEntity<ErrorResponse> handleArticleNotFound(
            ArticleNotFoundException e) {

        ErrorResponse response = new ErrorResponse(
                "ARTICLE_NOT_FOUND",
                e.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    // 2. DTO 입력값 검증 실패: 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException e) {

        String message = "입력값이 올바르지 않습니다.";

        if (e.getBindingResult().getFieldError() != null) {
            message = e.getBindingResult()
                    .getFieldError().getField()
                    + ": "
                    + e.getBindingResult()
                    .getFieldError().getDefaultMessage();
        }

        ErrorResponse response = new ErrorResponse(
                "VALIDATION_ERROR",
                message
        );

        return ResponseEntity.badRequest().body(response);
    }

    // 3. 잘못된 JSON 또는 변환할 수 없는 값: 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson() {

        ErrorResponse response = new ErrorResponse(
                "VALIDATION_ERROR",
                "JSON 형식 또는 입력값이 올바르지 않습니다."
        );

        return ResponseEntity.badRequest().body(response);
    }

    // 4. 잘못된 URL 매개변수 또는 메서드 입력값: 400
    @ExceptionHandler({
            HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleInvalidParameter() {

        ErrorResponse response = new ErrorResponse(
                "VALIDATION_ERROR",
                "요청에 잘못된 입력값이 포함되어 있습니다."
        );

        return ResponseEntity.badRequest().body(response);
    }
}