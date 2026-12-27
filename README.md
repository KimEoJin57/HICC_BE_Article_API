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