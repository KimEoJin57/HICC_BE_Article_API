package com.hicc.article.repository;

import com.hicc.article.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 기사 데이터베이스의 저장, 조회, 수정, 삭제 담당
public interface ArticleRepository
        extends JpaRepository<Article, Long> {
    //여기서 두 가지 자료형을 전달함
    // 1.Article(관리할 Entity 클래스)
    //2. Long(Entity의 기본키 자료형): Article 클래스의 ID가 Long이므로..

    // 전체 기사를 ID 내림차순으로 조회
    List<Article> findAllByOrderByIdDesc();
}