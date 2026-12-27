# HICC 2026 동계방학 BE 개인과제

## 1. 프로젝트 개요

- 프로젝트명: 뉴스 기사 관리 REST API
- 개발자: 김어지니><
- 개발 목적: Spring Boot와 MySQL을 활용하여 뉴스 기사의
  생성, 조회, 수정, 삭제 기능을 제공하는 REST API 서버를 구현함

## 2. 개발 환경

- Java 21
- Spring Boot 4.2.1
- Gradle (Groovy)
- MySQL 8.0.46
- IntelliJ IDEA
- MySQL Workbench

### 주요 의존성

- Spring Web MVC
- Spring Data JPA
- MySQL Connector/J
- Validation

전체 의존성 및 빌드 설정은 build.gradle에 작성되어 있다.

## 3. 프로젝트 구조

```
com.hicc.article
├── ArticleApplication.java
├── config
│   └── JacksonConfig.java
├── controller
│   └── ArticleController.java
├── dto
│   ├── ArticleRequest.java
│   ├── ArticleResponse.java
│   └── ArticleListResponse.java
├── entity
│   ├── Article.java
│   └── Category.java
├── exception
│   ├── ArticleNotFoundException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── repository
│   └── ArticleRepository.java
└── service
    └── ArticleService.java
```

Controller, Service, Repository로 계층을 분리하였으며,
Entity와 DTO를 구분하여 데이터베이스에 저장하는 객체와
API 요청 및 응답에 사용하는 객체를 별도로 관리하였다.

## 4. 구현 API

| HTTP Method | URL | 기능 | 성공 상태 코드 |
|---|---|---|---|
| POST | /api/articles | 기사 등록 | 201 |
| GET | /api/articles | 전체 기사 조회 | 200 |
| GET | /api/articles/{id} | 개별 기사 조회 | 200 |
| PUT | /api/articles/{id} | 기사 수정 | 200 |
| DELETE | /api/articles/{id} | 기사 삭제 | 204 |

## 5. 데이터베이스 구조

데이터베이스: article_db

테이블: article

| 필드 | 자료형 | 제약조건 |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| title | VARCHAR(100) | NOT NULL |
| content | VARCHAR(5000) | NOT NULL |
| author | VARCHAR(30) | NOT NULL |
| category | ENUM | TECH, SOCIETY, CULTURE |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

JPA와 Hibernate를 사용하여 Entity 클래스를 기반으로
테이블을 자동 생성하도록 구현하였다.

## 6. 데이터베이스 초기 설정

MySQL 서버 실행 후 관리자 계정으로 접속하여
다음 SQL문을 실행한다.

```sql
CREATE DATABASE IF NOT EXISTS article_db
    DEFAULT CHARACTER SET utf8mb4;

CREATE USER 'hicc_user'@'localhost'
IDENTIFIED BY '본인이_설정할_비밀번호';

GRANT ALL PRIVILEGES ON article_db.*
TO 'hicc_user'@'localhost';
```

사용자 계정이 이미 존재한다면 CREATE USER는 생략한다.

데이터베이스 테이블은 서버 최초 실행 시 Hibernate에
의해 생성되므로 별도의 CREATE TABLE은 필요하지 않다.

## 7. 서버 실행 방법

Java 21과 MySQL이 설치되어 있어야 한다.

프로젝트의 article 디렉터리로 이동한다.

macOS/Linux 터미널에서 다음 명령어를 실행한다.

```bash
read -rs DB_PASSWORD
```

MySQL의 hicc_user 계정 비밀번호를 입력한 후
Enter를 누른다.

```bash
export DB_PASSWORD
./gradlew bootRun
```

서버 실행 주소:

http://localhost:8080

데이터베이스 비밀번호는 환경변수를 통해 관리하며,
소스코드에 실제 비밀번호를 포함하지 않았다.

## 8. 예외 처리

다음과 같은 요청을 400 Bad Request로 처리한다.

- 필수 필드 누락
- 공백으로만 이루어진 문자열
- 글자 수 제한 위반
- 허용되지 않은 기사 분류
- 잘못된 JSON
- 정의되지 않은 추가 필드
- 잘못된 데이터 자료형

400 응답 형식:

```json
{
    "error": "VALIDATION_ERROR",
    "message": "입력값이 올바르지 않습니다."
}
```

존재하지 않는 기사를 조회, 수정, 삭제하는 경우
404 Not Found를 반환한다.

```json
{
    "error": "ARTICLE_NOT_FOUND",
    "message": "해당 기사를 찾을 수 없습니다."
}
```

## 9. API 검증 결과

동아리에서 제공한 test_api.py를 사용하여 검증하였다.

서버가 실행 중인 상태에서 별도의 터미널을 열고,
test_api.py가 있는 상위 디렉터리에서 실행한다.

```bash
python3 test_api.py
```

실행 결과:

```
[통과] 간이 자동 검증 21개 조건.
서버 재시작 후 데이터 유지 여부는 별도로 확인하세요.
```

자동 검증 결과: 21개 조건 모두 통과

자동 검증을 통해 기사 등록, 전체 조회, 개별 조회,
수정, 삭제 및 대표적인 400, 404 오류 응답을 확인하였다.

## 10. 데이터 영속성 검증

1. POST 요청을 통해 테스트 기사를 등록하였다.
2. MySQL Workbench에서 기사가 실제 데이터베이스에
   저장된 것을 확인하였다.
3. Spring Boot 서버를 종료하고 다시 실행하였다.
4. GET 요청을 통해 기존 기사가 유지되는 것을 확인하였다.

검증에 사용한 기사 ID: 2

서버 재시작 후에도 기사 ID, 내용, 생성 시각 및
수정 시각이 유지되는 것을 확인하였다.

## 11. 주요 구현 특징

- Spring Data JPA를 이용한 CRUD 구현
- ID 내림차순 기사 목록 조회
- DTO를 통한 요청 및 응답 데이터 분리
- Validation을 통한 입력값 검증
- Jackson을 이용한 엄격한 JSON 역직렬화 설정
- GlobalExceptionHandler를 이용한 공통 예외 처리
- Transaction과 Dirty Checking을 이용한 기사 수정
- MySQL을 이용한 데이터 영속성 확보
- 환경변수를 이용한 데이터베이스 비밀번호 관리

## 주요 기능 구현 및 학습 내용

### 1. Entity와 데이터베이스 매핑

`Article.java`

기존에는 SQL문을 직접 작성하여 데이터베이스를
사용했지만, 이번 과제에서는 JPA를 사용하여
Java 객체와 MySQL 테이블을 연결하였습니다.

```java
@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 5000)
    private String content;
}
```

- @Entity: JPA에서 관리하는 엔티티 클래스임을 지정
- @Table: 매핑할 데이터베이스 테이블 지정
- @Id: 기본키 지정
- @GeneratedValue: 기본키 자동 생성
- @Column: 데이터베이스 컬럼의 제약조건 설정

직접 CREATE TABLE 문을 작성하지 않아도
Entity 클래스의 설정을 통해 테이블을 생성할 수 있다는
점을 확인하였습니다.(ai를 통해 간단히 배우고 구현함)


### 2. Enum을 활용한 기사 분류

`Category.java`

과제 명세에서 허용하는 기사 분류가 정해져 있으므로
Enum을 사용하여ㅆ습니다.

```java
public enum Category {
    TECH,
    SOCIETY,
    CULTURE
}
```

`Article.java`

```java
@Enumerated(EnumType.STRING)
@Column(nullable = false)
private Category category;
```

EnumType.STRING을 사용하여 데이터베이스에
숫자가 아닌 실제 분류 이름이 저장되도록 하였습니다.


### 3. Spring Data JPA를 이용한 데이터베이스 접근

`ArticleRepository.java`

```java
public interface ArticleRepository
        extends JpaRepository<Article, Long> {

    List<Article> findAllByOrderByIdDesc();
}
```

JpaRepository를 상속 -> 기본적인 저장, 조회,
수정, 삭제 기능을 사용할 수 있도록 하였습니다.

제네릭의 첫 번째 자료형인 Article은 관리할 Entity이고,
두 번째 자료형인 Long은 기본키의 자료형입니다.

전체 기사 목록을 ID 내림차순으로 조회하기 위해
findAllByOrderByIdDesc() 메서드를 추가하였습니다.

메서드 이름을 규칙에 맞게 작성하면
Spring Data JPA가 조회 쿼리를 생성한다는 점을
학습하였습니다.


### 4. 계층별 역할 분리

하나의 클래스에서 모든 기능을 처리하지 않고
Controller, Service, Repository로 역할을 분리하였습니다.

HTTP 요청
→ Controller
→ Service
→ Repository
→ MySQL

- Controller: HTTP 요청을 받고 응답을 반환
- Service: 기사 등록, 조회, 수정, 삭제 로직 처리
- Repository: 데이터베이스 접근
- Entity: 데이터베이스와 매핑되는 객체
- DTO: 요청 및 응답 데이터 전달

각 클래스의 역할을 분리하여 코드의 구조와
처리 과정을 쉽게 파악할 수 있도록 하였습니다.


### 5. DTO와 사용자 입력값 검증

`ArticleRequest.java`

기사 등록 및 수정 요청에서 전달되는 데이터를
검증하기 위해 Validation 어노테이션을 사용하였습니다.

```java
@NotBlank
@CodePointLength(min = 1, max = 100)
String title
```

제목, 본문, 작성자의 필수 입력 여부와
문자열 길이를 검증하도록 하였습니다.

또한 Entity를 HTTP 요청 및 응답에 직접 사용하지 않고
별도의 DTO를 작성하여 데이터베이스에 저장되는 정보와
외부에 전달하는 데이터를 구분하였습니다.


### 6. 예외 처리 및 HTTP 상태 코드

`ArticleController.java`
`ArticleNotFoundException.java`
`GlobalExceptionHandler.java`

존재하지 않는 기사에 대한 요청이나 잘못된 입력이
전달된 경우 과제 명세에 맞는 HTTP 상태 코드와
오류 응답을 반환하도록 구현하였습니다.

기사 삭제가 성공했을 때는 응답 본문 없이
204 No Content를 반환하도록 하였습니다.

```java
articleService.deleteArticle(id);

return ResponseEntity.noContent().build();
```

정상적으로 기능을 수행하는 것뿐만 아니라
HTTP 상태 코드 역시 API 명세와 일치해야 한다는
점을 확인하였습니다.


### 7. JSON 데이터 검증

`JacksonConfig.java`
`application.properties`

JSON 요청에서 잘못된 자료형이나 정의되지 않은
필드가 전달되는 경우 이를 허용하지 않도록
데이터 변환 규칙을 설정하였습니다.

```properties
spring.jackson.deserialization.fail-on-unknown-properties=true
spring.jackson.deserialization.fail-on-trailing-tokens=true
```

자동 형변환으로 인해 잘못된 입력이 정상적인 요청으로
처리될 수 있다는 점을 고려하여 검증을 강화하였습니다.


### 8. 데이터 영속성

`application.properties`

```properties
spring.jpa.hibernate.ddl-auto=update
```

MySQL을 사용하여 서버가 종료되더라도
등록된 데이터가 유지되도록 하였습니다.

실제로 API를 이용해 기사를 등록하고,
MySQL Workbench에서 저장된 데이터를 확인하였습니다.

이후 Spring Boot 서버를 종료하고 다시 실행한 뒤
GET 요청을 통해 동일한 기사가 조회되는 것을
확인하였습니다.(캡쳐본 첨부함)


## 과제를 통해 학습한 점

기존 2학기 수업헤서는 SQL문을 직접 작성하여
데이터를 관리하였지만, 동아리 과제를 통해 Spring Boot와
JPA를 사용하여 데이터베이스를 연동해 보았음.

Controller에서 받은 요청이 Service와 Repository를 거쳐
데이터베이스에 전달되는 과정을 이해할 수 있었는데.. 조금더 공부를 해야겠다고 느꼈습니다아....

또한 CRUD 구현뿐만 아니라 DTO를 이용한 데이터 검증,
예외 처리, HTTP 상태 코드 반환 등도 API 구현에서
중요한 요소라는 것을 학습하였습니다.(CRUD 구현,DTO개념을 학습했는데 추가 공부가 필요할 듯 하다..엉엉슨)

마지막으로 Git과 GitHub를 이용하여 프로젝트의
변경 이력을 관리하고 원격 저장소에 업로드하는 과정도
직접 진행하였습니다.