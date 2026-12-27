package com.hicc.article.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

// 데이터베이스의 article 테이블과 매핑되는 클래스
@Entity //	JPA가 관리하는 엔티티 클래스임을 지정 : Article Java 클래스와 article MySQL 테이블 연결
@Table(name = "article") //매핑할 데이터베이스 테이블 이름 지정
public class Article {

    // 1. 기사 번호: 기본키, 자동 증가
    @Id // 기본키(PK) 지정
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 기본키 자동 생성 (데이터베이스의 ID 자동 생성 기능 사용)
    private Long id;

    // 2. 기사 제목 : sql의 title VARCHAR(100) NOT NULL 에 대응
    @Column(nullable = false, length = 100)
    private String title;

    // 3. 기사 본문
    @Column(nullable = false, length = 5000)
    private String content;

    // 4. 기사 작성자
    @Column(nullable = false, length = 30)
    private String author;

    // 5. 기사 분류
    @Enumerated(EnumType.STRING) //Enum을 데이터베이스에 어떤 형태로 저장할지 지정하는 어노테이션
    @Column(nullable = false)
    private Category category;

    // 6. 기사 생성 시각
    @Column(nullable = false, updatable = false)
    private Instant createdAt; //Instant는 UTC 기준으로 특정 시점을 표현하는 Java 자료형

    // 7. 기사 수정 시각
    @Column(nullable = false)
    private Instant updatedAt;

    // JPA에서 사용하는 기본 생성자
    protected Article() {
    }

    // 기존 기사의 내용을 수정하는 메서드
    public void update(String title, String content,
                       String author, Category category) {

        this.title = title;
        this.content = content;
        this.author = author;
        this.category = category;

        // 수정 시각 갱신
        this.updatedAt = Instant.now()
                .truncatedTo(ChronoUnit.MILLIS);
    }

    // 새로운 기사 객체를 생성하기 위한 생성자
    public Article(String title, String content,
                   String author, Category category) {

        this.title = title;
        this.content = content;
        this.author = author;
        this.category = category;

        this.createdAt = Instant.now()
                .truncatedTo(ChronoUnit.MILLIS);
        this.updatedAt = this.createdAt;


    }

    // Getter 메서드
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getAuthor() {
        return author;
    }

    public Category getCategory() {
        return category;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}