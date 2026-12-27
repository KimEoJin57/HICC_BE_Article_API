package com.hicc.article.service;

import com.hicc.article.dto.ArticleRequest;
import com.hicc.article.dto.ArticleResponse;
import com.hicc.article.dto.ArticleListResponse;
import com.hicc.article.entity.Article;
import com.hicc.article.repository.ArticleRepository;
import com.hicc.article.exception.ArticleNotFoundException;
import com.hicc.article.entity.Category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 기사 관리 비즈니스 로직을 담당하는 클래스
@Service //@Service : Spring에게 이 클래스가 서비스 로직을 담당한다는 사실을 알림
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;

    // 생성자를 통한 Repository 의존성 주입(DI)
    //일반적인 Java 코드에서는 필요한 객체를 직접 생성했지만,
    //Spring에서는 필요한 객체를 Spring이 전달해 주도록 할 수 있음
    //ArticleRepository 객체를 직접 생성하는 대신 생성자의 매개변수로 전달받음
    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    // 1. 기사 등록
    @Transactional
    //@Transactional : Spring이 메서드의 트랜잭션을 관리하도록 설정하는 어노테이션
    //일반적으로는 정상적으로 처리가 끝나면 COMMIT / 처리 중 RuntimeException이 발생하면 ROLLBACK
    public ArticleResponse createArticle(ArticleRequest request) {

        Article article = new Article( //기사 객체 생성
                request.title(),
                request.content(),
                request.author(),
                Category.valueOf(request.category())
        );

        Article savedArticle = articleRepository.save(article); //DB에 저장하는 상속된 메서드 호출

        return ArticleResponse.from(savedArticle); //Entity를 응답 DTO로 변환
    }

    // 2. 전체 기사 조회
    public ArticleListResponse getAllArticles() {

        List<Article> articles =
                articleRepository.findAllByOrderByIdDesc();
        //앞에서 Repository에 직접 정의한 메서드를 사용

        List<ArticleResponse> responses = articles.stream()
                .map(ArticleResponse::from)
                .toList();
        //Entity 리스트를 DTO 리스트로 변환return articleRepository.findById(id)
        //        .orElseThrow(ArticleNotFoundException::new);

        return new ArticleListResponse(
                responses,
                responses.size()
        );
    }

    // 3. 개별 기사 조회
    public ArticleResponse getArticle(Long id) {

        Article article = findArticle(id);

        return ArticleResponse.from(article);
    }

    // 4. 기사 수정
    @Transactional
    public ArticleResponse updateArticle(
            Long id, ArticleRequest request) {

        Article article = findArticle(id);

        article.update(
                request.title(),
                request.content(),
                request.author(),
                Category.valueOf(request.category())
        );

        return ArticleResponse.from(article);
    }

    // 5. 기사 삭제
    @Transactional
    public void deleteArticle(Long id) {

        Article article = findArticle(id);

        articleRepository.delete(article);
    }
    //먼저 존재 여부를 확인하고 기사를 삭제, 존재하지 않으면 예외 발생

    // 공통 메서드: ID에 해당하는 기사 조회
    private Article findArticle(Long id) {

        return articleRepository.findById(id)
                .orElseThrow(ArticleNotFoundException::new);
        // 기사가 존재하면 Article 객체 반환
        // 존재하지 않으면 ArticleNotFoundException 발생
    }
}