# Todo List Project Notes

Java, Spring Boot, Spring Security, JPA, Thymeleaf, MySQL로 만든 로그인 기반 Todo List 프로젝트입니다.

## 현재 구현한 기능

- 일반 회원가입
- 일반 로그인
- 로그아웃
- 로그인한 사용자별 Todo 관리
- Todo 작성
- Todo 완료 상태 변경
- Todo 삭제
- Todo 날짜 지정
- 월별 달력 형태의 Todo 화면

## 실행 환경

- Java
- Spring Boot
- Gradle
- MySQL
- Thymeleaf
- Spring Security
- Spring Data JPA

## DB 준비

MySQL에서 `todolist` 데이터베이스를 먼저 생성합니다.

```sql
CREATE DATABASE todolist;
```

`src/main/resources/application.properties`에 DB 연결 정보를 설정합니다.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todolist?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
spring.datasource.username=본인_mysql_계정
spring.datasource.password=본인_mysql_비밀번호
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## 주요 파일 구조

```text
src/main/java/com/example/todolist
 ├─ config
 │   └─ SecurityConfig.java
 ├─ controller
 │   ├─ LoginController.java
 │   ├─ SignupController.java
 │   └─ TodoController.java
 ├─ dto
 │   └─ CalendarDay.java
 ├─ entity
 │   ├─ SignupRequest.java
 │   ├─ Todo.java
 │   ├─ TodoRequest.java
 │   └─ User.java
 ├─ repository
 │   ├─ TodoRepository.java
 │   └─ UserRepository.java
 ├─ security
 │   ├─ CustomUserDetails.java
 │   └─ CustomUserDetailsService.java
 └─ service
     ├─ TodoService.java
     └─ UserService.java
```

## 회원 기능 흐름

회원가입은 직접 구현하고, 로그인 처리는 Spring Security가 담당합니다.

```text
/signup GET
→ 회원가입 화면

/signup POST
→ 이메일 중복 확인
→ 비밀번호 BCrypt 암호화
→ User 저장
→ /login 이동

/login GET
→ 로그인 화면

/login POST
→ Spring Security가 처리
→ CustomUserDetailsService에서 이메일로 User 조회
→ PasswordEncoder로 비밀번호 검증
→ 성공 시 /todos 이동
```

## User Entity 설계

`User`는 회원 정보를 저장하는 Entity입니다.

주요 필드:

```text
id
email
password
name
role
provider
providerId
createdAt
updatedAt
```

`role`은 `USER`, `ADMIN`으로 권한을 구분합니다.

`provider`는 로그인 방식을 구분합니다.

```text
LOCAL
GOOGLE
NAVER
KAKAO
```

현재 일반 로그인 사용자는 `provider = LOCAL`로 저장합니다.

## Spring Security 구조

`SecurityConfig`에서 URL 접근 권한, 폼 로그인, 로그아웃, 비밀번호 암호화를 설정합니다.

중요한 설정:

```java
.formLogin(form -> form
    .loginPage("/login")
    .loginProcessingUrl("/login")
    .usernameParameter("email")
    .passwordParameter("password")
    .defaultSuccessUrl("/todos", true)
)
```

`usernameParameter("email")`을 사용하기 때문에 로그인 form의 input name도 `email`이어야 합니다.

```html
<input type="email" name="email">
<input type="password" name="password">
```

`CustomUserDetails`는 Entity가 아닙니다.  
`User` Entity를 Spring Security가 이해할 수 있게 감싸는 인증용 객체입니다.

`CustomUserDetailsService`는 로그인 시 이메일로 사용자를 조회합니다.

## Todo 기능 흐름

Todo는 반드시 로그인한 `User`와 연결됩니다.

```text
GET /todos
→ 로그인 사용자 조회
→ 선택된 year/month 계산
→ 해당 월 Todo 조회
→ 날짜별로 Todo 묶기
→ CalendarDay 리스트 생성
→ todos.html 출력

POST /todos
→ Todo 작성
→ 로그인한 User와 dueDate를 함께 저장
→ /todos로 리다이렉트

POST /todos/{id}/toggle
→ 본인 Todo인지 확인
→ 완료 상태 변경
→ /todos로 리다이렉트

POST /todos/{id}/delete
→ 본인 Todo인지 확인
→ 삭제
→ /todos로 리다이렉트
```

## Todo Entity 설계

주요 필드:

```text
id
title
content
completed
dueDate
user
createdAt
updatedAt
```

`Todo`와 `User`는 다대일 관계입니다.

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

Todo를 저장할 때는 반드시 로그인한 User를 같이 저장해야 합니다.

```java
new Todo(title, content, dueDate, user)
```

## TodoRepository

사용자별 Todo 조회:

```java
List<Todo> findByUserOrderByIdDesc(User user);
```

월별 Todo 조회:

```java
List<Todo> findByUserAndDueDateBetweenOrderByDueDateAsc(
    User user,
    LocalDate startDate,
    LocalDate endDate
);
```

전체 `findAll()`을 사용하면 다른 사용자의 Todo까지 보일 수 있으므로, 로그인 사용자 기준으로 조회해야 합니다.

## CalendarDay DTO

`CalendarDay`는 Entity가 아닙니다.  
DB에 저장하지 않고, 달력 화면에 넘겨주기 위한 DTO입니다.

```text
date
currentMonth
todos
```

역할:

```text
date          → 달력 칸의 날짜
currentMonth  → 현재 월 날짜인지 여부
todos         → 해당 날짜의 Todo 목록
```

`TodoController`에서 `CalendarDay` 리스트를 만들어 `todos.html`로 전달합니다.

## todos.html

`todos.html`은 Thymeleaf template이므로 위치는 다음과 같습니다.

```text
src/main/resources/templates/todos.html
```

화면에서 사용하는 주요 model 값:

```text
calendarDays
todoRequest
year
month
```

날짜별 Todo 출력:

```html
<div class="day" th:each="day : ${calendarDays}">
  <div class="day-number" th:text="${day.date.dayOfMonth}">1</div>

  <div class="todo" th:each="todo : ${day.todos}">
    <span th:text="${todo.title}">Todo</span>
  </div>
</div>
```

## 지금까지 해결한 오류

### DataSource 오류

오류:

```text
Failed to configure a DataSource: 'url' attribute is not specified
```

원인:

```text
JPA 의존성은 있는데 MySQL 연결 설정이 없었음
```

해결:

```text
application.properties에 spring.datasource.* 설정 추가
MySQL에 todolist DB 생성
```

### Security requestMatchers 오류

오류:

```text
pattern must start with a /
```

원인:

```java
"login"
"signup"
```

처럼 `/` 없이 작성했기 때문입니다.

해결:

```java
"/login"
"/signup"
```

### 리디렉션 반복

원인:

```text
login.html, signup.html이 static 폴더에 있었음
```

Controller에서 `return "login"`을 사용하면 Thymeleaf는 `templates/login.html`을 찾습니다.

해결:

```text
src/main/resources/templates/login.html
src/main/resources/templates/signup.html
```

### PathVariable, RequestParam 이름 오류

오류:

```text
Name for argument of type [java.lang.Long] not specified
Name for argument of type [java.lang.Integer] not specified
```

해결:

```java
@PathVariable("id") Long id
```

```java
@RequestParam(name = "year", required = false) Integer year
@RequestParam(name = "month", required = false) Integer month
```

### Thymeleaf template parsing 오류

원인:

```text
HTML 태그 따옴표가 닫히지 않음
th:action 문법 오류
CalendarDay 필드명과 화면 표현식 불일치
```

해결:

```text
placeholder 따옴표 닫기
th:action="@{/todos/{id}/toggle(id=${todo.id})}" 형태로 수정
CalendarDay 필드명을 date로 맞춤
```

### TodoService 오류

원인:

```text
Todo 생성자 인자 순서와 TodoService의 new Todo(...) 호출 순서가 달랐음
TodoRepository 메서드 인자 개수가 맞지 않았음
LocalDate 필드에 @NotBlank를 사용함
```

해결:

```java
new Todo(
    request.getTitle(),
    request.getContent(),
    request.getDueDate(),
    user
)
```

```java
List<Todo> findByUserOrderByIdDesc(User user);
```

```java
@NotNull
private LocalDate dueDate;
```

## 실행

```powershell
.\gradlew.bat bootRun
```

현재 설정된 포트는 `application.properties`의 `server.port` 값을 따릅니다.

예:

```text
http://localhost:8888/login
http://localhost:8888/signup
http://localhost:8888/todos
```

## 다음에 할 수 있는 개선

- Todo 수정 화면 추가
- 이전 달/다음 달 버튼 추가
- 달력 앞뒤 빈 날짜 채우기
- CSRF 다시 활성화
- 구글 OAuth2 로그인 추가
- 네이버/카카오 소셜 로그인 추가
- 깨진 한글 주석 UTF-8로 정리
- `SignupRequest`, `TodoRequest`를 `entity` 패키지에서 `dto` 패키지로 이동
