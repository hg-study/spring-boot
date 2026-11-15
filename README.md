## Spring Boot

### 목차

- [SB01Init](#sb01init)
    - [Init](#init)
- [SB02LombokDi](#sb02lombokdi)
    - [Lombok DI](#lombok-di)
- [SB03Param](#sb03param)
    - [Param](#param)
- [SB04DataValidation](#sb04datavalidation)
    - [Data Validation](#data-validation)
- [SB05Exception](#sb05exception)
    - [Exception](#exception)
- [SB06Thymeleaf](#sb06thymeleaf)
    - [Thymeleaf](#thymeleaf)
- [SB07Datasource](#sb07datasource)
    - [Datasource](#datasource)
- [SB08Mybatis](#sb08mybatis)
    - [Mybatis](#mybatis)
- [SB09OrmJpa](#sb09ormjpa)
    - [ORM JPA](#orm-jpa)
- [SB10TxJpa](#sb10txjpa)
    - [Transaction](#transaction)
- [SB10TxMybatis](#sb10txmybatis)
- [SB11RestController](#sb11restcontroller)
    - [Rest Controller](#rest-controller)
- [SB12RestfulApi](#sb12restfulapi)
    - [External Api](#external-api)
- [SB13FileUpDown](#sb13fileupdown)
    - [File Up Down](#file-up-down)
- [SB14Aop](#sb14aop)
    - [Aop](#aop)
- [SB15Interceptor](#sb15interceptor)
    - [Interceptor](#interceptor)
- [SB16Scheduled](#sb16scheduled)
    - [Scheduled](#scheduled)
- [SB17Listener](#sb17listener)
    - [Listener](#listener)
- [SB18HandlerMapping](#sb18handlermapping)
    - [Handler Mapping](#handler-mapping)
- [SB22Batch](#sb22batch)
    - [Batch](#batch)
- [SB23SwaggerUi](#sb23swaggerui)
    - [Swagger Ui](#swagger-ui)
- [SB24Properties](#sb24properties)
    - [Properties](#properties)
- [SB19SecurityInit](#sb19securityinit)
    - [Security Init](#security-init)
- [SB19SecurityOauth2](#sb19securityoauth2)
    - [Security Oauth2](#security-oauth2)
- [SB19SecurityJwt](#sb19securityjwt)
    - [Security Jwt](#security-jwt)
- [SB19SecurityRedis](#sb19securityredis)
    - [Security Redis](#security-redis)

<br>

---

### SB01Init
> 프로젝트 생성과 구조

#### 프로젝트 생성과 구조
- [Init 이론](./Theory/01Init.md)
    - [시작 클래스](./SB01Init/src/main/java/com/example/demo/DemoApplication.java)
    - [war 초기화](./SB01Init/src/main/java/com/example/demo/ServletInitializer.java)
    - [컨텍스트 테스트](./SB01Init/src/test/java/com/example/demo/DemoApplicationTests.java)
    - [build.gradle](./SB01Init/build.gradle)
    - [settings.gradle](./SB01Init/settings.gradle)
    - [application.properties](./SB01Init/src/main/resources/application.properties)
    - [홈 컨트롤러](./SB01Init/src/main/java/com/example/demo/Controller/HomeController.java)
    - [홈 화면](./SB01Init/src/main/webapp/WEB-INF/views/index.jsp)

### SB02LombokDi
> Lombok과 의존성 주입

#### Lombok과 의존성 주입
- [Lombok DI 이론](./Theory/02LombokDi.md)
    - [DTO](./SB02LombokDi/src/main/java/com/example/demo/Dtos/PersonDTO.java)
    - [DTO 테스트](./SB02LombokDi/src/test/java/com/example/demo/Dtos/PersonDTOTest.java)
    - [컴포넌트](./SB02LombokDi/src/main/java/com/example/demo/Component/PersonComponent.java)
    - [설정](./SB02LombokDi/src/main/java/com/example/demo/Config/PersonConfig.java)
    - [DI 테스트](./SB02LombokDi/src/test/java/com/example/demo/DiTest/DiTest.java)

### SB03Param
> 요청 파라미터 받기

#### 요청 파라미터 받기
- [Param 이론](./Theory/03Param.md)
    - [파라미터 컨트롤러](./SB03Param/src/main/java/com/example/demo/Controller/ParamController.java)
    - [사람 DTO](./SB03Param/src/main/java/com/example/demo/Dtos/PersonDTO.java)
    - [메모 DTO](./SB03Param/src/main/java/com/example/demo/Dtos/MemoDTO.java)
    - [메모 컨트롤러](./SB03Param/src/main/java/com/example/demo/Controller/MemoController.java)
    - [메모 폼](./SB03Param/src/main/webapp/WEB-INF/views/memo/add.jsp)
    - [홈 컨트롤러](./SB03Param/src/main/java/com/example/demo/Controller/HomeController.java)
    - [Model 결과 화면](./SB03Param/src/main/webapp/WEB-INF/views/param/page11.jsp)
    - [DTO 결과 화면](./SB03Param/src/main/webapp/WEB-INF/views/param/page12.jsp)
    - [서블릿 방식 결과 화면](./SB03Param/src/main/webapp/WEB-INF/views/param/page14.jsp)
    - [Forward 결과 화면](./SB03Param/src/main/webapp/WEB-INF/views/param/forward/step2.jsp)
    - [Redirect 결과 화면](./SB03Param/src/main/webapp/WEB-INF/views/param/redirect/step2.jsp)
    - [연습문제 컨트롤러](./SB03Param/src/main/java/com/example/demo/Controller/ExController.java)

### SB04DataValidation
> 데이터 유효성 검증

#### 데이터 검증과 오류 메시지
- [Data Validation 이론](./Theory/04DataValidation.md)
    - [build.gradle](./SB04DataValidation/build.gradle)
    - [메모 DTO](./SB04DataValidation/src/main/java/com/example/demo/Dtos/MemoDTO.java)
    - [회원 검증 DTO](./SB04DataValidation/src/main/java/com/example/demo/Dtos/ExUserDto.java)
    - [메모 컨트롤러](./SB04DataValidation/src/main/java/com/example/demo/Controller/MemoController.java)
    - [메모 입력 폼](./SB04DataValidation/src/main/webapp/WEB-INF/views/memo/add.jsp)
    - [가입 폼](./SB04DataValidation/src/main/webapp/WEB-INF/views/ex/form.jsp)
    - [가입 완료](./SB04DataValidation/src/main/webapp/WEB-INF/views/ex/form_ok.jsp)
    - [연습문제 컨트롤러](./SB04DataValidation/src/main/java/com/example/demo/Controller/ExController.java)
    - [파라미터 컨트롤러](./SB04DataValidation/src/main/java/com/example/demo/Controller/ParamController.java)

### SB05Exception
> 예외 처리

#### 예외 처리
- [Exception 이론](./Theory/05Exception.md)
    - [연습문제 컨트롤러](./SB05Exception/src/main/java/com/example/demo/Controller/ExController.java)
    - [예외 테스트 컨트롤러](./SB05Exception/src/main/java/com/example/demo/Controller/ExceptionTestController.java)
    - [전역 예외 처리기](./SB05Exception/src/main/java/com/example/demo/Controller/GlobalException/GlobalExceptionHandler.java)
    - [전역 오류 화면](./SB05Exception/src/main/webapp/WEB-INF/views/global/error3.jsp)
    - [업무 예외](./SB05Exception/src/main/java/com/example/demo/Exceptions/MyBizException.java)
    - [오류 화면](./SB05Exception/src/main/webapp/WEB-INF/views/ex/error.jsp)
    - [나눗셈 폼](./SB05Exception/src/main/webapp/WEB-INF/views/ex/calc.jsp)
    - [숫자 화면](./SB05Exception/src/main/webapp/WEB-INF/views/ex/ex03.jsp)

### SB06Thymeleaf
> Thymeleaf 템플릿

#### Thymeleaf로 화면 만들기
- [Thymeleaf 이론](./Theory/06Thymeleaf.md)
    - [build.gradle](./SB06Thymeleaf/build.gradle)
    - [application.properties](./SB06Thymeleaf/src/main/resources/application.properties)
    - [테스트 컨트롤러](./SB06Thymeleaf/src/main/java/com/example/demo/Controller/ThymeleafTestController.java)
    - [타임리프 화면](./SB06Thymeleaf/src/main/resources/templates/th/index.html)
    - [헤더 조각](./SB06Thymeleaf/src/main/resources/templates/th/fragments/header.html)
    - [푸터 조각](./SB06Thymeleaf/src/main/resources/templates/th/fragments/footer.html)

### SB07Datasource
> DataSource와 JDBC

#### DataSource와 커넥션 풀
- [Datasource 이론](./Theory/07Datasource.md)
    - [build.gradle](./SB07Datasource/build.gradle)
    - [DataSource 설정](./SB07Datasource/src/main/java/com/example/demo/Config/DataSourceConfig.java)
    - [application.properties](./SB07Datasource/src/main/resources/application.properties)
    - [스키마](./SB07Datasource/sql/schema.sql)
    - [메모 DAO](./SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java)
    - [메모 DTO](./SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)
    - [메모 컨트롤러](./SB07Datasource/src/main/java/com/example/demo/Controller/MemoController.java)
    - [메모 목록 화면](./SB07Datasource/src/main/resources/templates/memo/list.html)
    - [메모 입력 화면](./SB07Datasource/src/main/resources/templates/memo/add.html)
    - [메모 수정 화면](./SB07Datasource/src/main/resources/templates/memo/update.html)
    - [메모 오류 화면](./SB07Datasource/src/main/resources/templates/memo/error.html)
    - [홈 화면](./SB07Datasource/src/main/resources/templates/index.html)
    - [전체 오류 화면](./SB07Datasource/src/main/resources/templates/error/error3.html)
    - [전역 예외 처리기](./SB07Datasource/src/main/java/com/example/demo/Controller/GlobalException/GlobalExceptionHandler.java)
    - [홈 컨트롤러](./SB07Datasource/src/main/java/com/example/demo/Controller/HomeController.java)
    - [시작 클래스](./SB07Datasource/src/main/java/com/example/demo/DemoApplication.java)
    - [DataSource 테스트](./SB07Datasource/src/test/java/com/example/demo/Config/DataSourceTest.java)
    - [DAO 테스트](./SB07Datasource/src/test/java/com/example/demo/Domain/Common/Daos/MemoDAOTest.java)
    - [도서 DAO](./SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/ExBookDAO.java)
    - [도서 DTO](./SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/BookDTO.java)
    - [도서 컨트롤러](./SB07Datasource/src/main/java/com/example/demo/Controller/ExBookController.java)
    - [도서 목록](./SB07Datasource/src/main/resources/templates/exbook/list.html)
    - [도서 등록](./SB07Datasource/src/main/resources/templates/exbook/add.html)
    - [도서 수정](./SB07Datasource/src/main/resources/templates/exbook/update.html)

### SB08Mybatis
> MyBatis SQL 매퍼

#### MyBatis로 SQL 다루기
- [Mybatis 이론](./Theory/08Mybatis.md)
    - [build.gradle](./SB08Mybatis/build.gradle)
    - [MyBatis 설정](./SB08Mybatis/src/main/java/com/example/demo/Config/MybatisConfig.java)
    - [설정 테스트](./SB08Mybatis/src/test/java/com/example/demo/Config/MybatisConfigTest.java)
    - [DataSource 테스트](./SB08Mybatis/src/test/java/com/example/demo/Config/DataSourceTest.java)
    - [application.properties](./SB08Mybatis/src/main/resources/application.properties)
    - [스키마](./SB08Mybatis/sql/schema.sql)
    - [메모 매퍼](./SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/MemoMapper.java)
    - [메모 매퍼 테스트](./SB08Mybatis/src/test/java/com/example/demo/Domain/Common/Mapper/MemoMapperTest.java)
    - [메모 매퍼 XML](./SB08Mybatis/src/main/resources/mapper/MemoMapper.xml)
    - [메모 DAO](./SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java)
    - [메모 컨트롤러](./SB08Mybatis/src/main/java/com/example/demo/Controller/MemoController.java)
    - [메모 목록 화면](./SB08Mybatis/src/main/resources/templates/memo/list.html)
    - [상품 매퍼](./SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/ProductMapper.java)
    - [상품 매퍼 XML](./SB08Mybatis/src/main/resources/mapper/ProductMapper.xml)
    - [상품 DAO](./SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/ProductDAO.java)
    - [상품 DTO](./SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Dtos/ProductDTO.java)
    - [상품 컨트롤러](./SB08Mybatis/src/main/java/com/example/demo/Controller/ProductController.java)
    - [상품 목록 화면](./SB08Mybatis/src/main/resources/templates/product/list.html)
    - [상품 등록 화면](./SB08Mybatis/src/main/resources/templates/product/add.html)

### SB09OrmJpa
> JPA와 ORM

#### JPA로 객체와 DB 연결
- [ORM JPA 이론](./Theory/09OrmJpa.md)
    - [JPA 설정](./SB09OrmJpa/src/main/java/com/example/demo/Config/JPAConfig.java)
    - [build.gradle](./SB09OrmJpa/build.gradle)
    - [application.properties](./SB09OrmJpa/src/main/resources/application.properties)
    - [스키마 SQL](./SB09OrmJpa/src/main/resources/schema.sql)
    - [데이터 SQL](./SB09OrmJpa/src/main/resources/data.sql)
    - [DataSource 설정](./SB09OrmJpa/src/main/java/com/example/demo/Config/DataSourceConfig.java)
    - [DataSource 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Config/DataSourceTest.java)
    - [메모 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Memo.java)
    - [도서 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Book.java)
    - [회원 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/User.java)
    - [메모 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/MemoRepository.java)
    - [메모 컨트롤러](./SB09OrmJpa/src/main/java/com/example/demo/Controller/MemoController.java)
    - [메모 Repository 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/MemoRepositoryTest.java)
    - [메모 목록 화면](./SB09OrmJpa/src/main/resources/templates/memo/list.html)
    - [메모 수정 화면](./SB09OrmJpa/src/main/resources/templates/memo/update.html)
    - [전체 오류 화면](./SB09OrmJpa/src/main/resources/templates/error/error3.html)
    - [도서 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/BookRepository.java)
    - [도서 Repository 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/BookRepositoryTest.java)
    - [회원 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java)
    - [회원 Repository 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/UserRepositoryTest.java)
    - [페이지 DTO](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/PageDTO.java)
    - [페이지 블럭](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/PageBlock.java)
    - [메모 DTO](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)
    - [대여 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Lend.java)
    - [대여 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/LendRepository.java)
    - [대여 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Entity/LendTest.java)
    - [게시글 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExBoard.java)
    - [댓글 엔티티](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExReply.java)
    - [게시글 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepository.java)
    - [댓글 Repository](./SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepository.java)
    - [컨트롤러](./SB09OrmJpa/src/main/java/com/example/demo/Controller/ex/ExRelController.java)
    - [화면](./SB09OrmJpa/src/main/resources/templates/exrel/board.html)
    - [게시글 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepositoryTest.java)
    - [댓글 테스트](./SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepositoryTest.java)

### SB10TxJpa
> 트랜잭션 (JPA 와 MyBatis)

#### 트랜잭션과 rollback
- [Transaction 이론](./Theory/10Transaction.md)
    - [서비스 인터페이스](./SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoService.java)
    - [서비스 구현](./SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java)
    - [메모 DTO](./SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)
    - [메모 컨트롤러](./SB10TxJpa/src/main/java/com/example/demo/Controller/MemoController.java)
    - [서비스 테스트](./SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/MemoServiceTest.java)
    - [JPA 설정](./SB10TxJpa/src/main/java/com/example/demo/Config/JPAConfig.java)
    - [JPA 트랜잭션 설정](./SB10TxJpa/src/main/java/com/example/demo/Config/TxConfig.java)
    - [MyBatis 트랜잭션 설정](./SB10TxMybatis/src/main/java/com/example/demo/Config/TxConfig.java)
    - [JPA 트랜잭션 테스트 서비스](./SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java)
    - [JPA 트랜잭션 테스트](./SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java)
    - [MyBatis 트랜잭션 테스트 서비스](./SB10TxMybatis/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java)
    - [MyBatis 트랜잭션 테스트](./SB10TxMybatis/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java)

### SB10TxMybatis
> 트랜잭션 MyBatis 판

### SB11RestController
> REST 컨트롤러

#### REST 컨트롤러로 JSON 응답
- [Rest Controller 이론](./Theory/11RestController.md)
    - [REST 기본 컨트롤러](./SB11RestController/src/main/java/com/example/demo/Controller/RestBasicController.java)
    - [build.gradle](./SB11RestController/build.gradle)
    - [RESTful 상품 컨트롤러](./SB11RestController/src/main/java/com/example/demo/Controller/RestItemController.java)
    - [메모 REST 컨트롤러](./SB11RestController/src/main/java/com/example/demo/Controller/MemoRestController.java)
    - [시작 클래스](./SB11RestController/src/main/java/com/example/demo/DemoApplication.java)
    - [JPA 설정](./SB11RestController/src/main/java/com/example/demo/Config/JPAConfig.java)
    - [트랜잭션 설정](./SB11RestController/src/main/java/com/example/demo/Config/TxConfig.java)
    - [XHR 화면](./SB11RestController/src/main/resources/templates/memo/rest/xhr.html)
    - [fetch 화면](./SB11RestController/src/main/resources/templates/memo/rest/fetch.html)
    - [jQuery 화면](./SB11RestController/src/main/resources/templates/memo/rest/jquery.html)
    - [axios 화면](./SB11RestController/src/main/resources/templates/memo/rest/axios.html)
    - [화면 목록](./SB11RestController/src/main/resources/templates/memo/rest/index.html)
    - [도서 DTO](./SB11RestController/src/main/java/com/example/demo/Domain/Common/Dtos/BookRestDTO.java)
    - [도서 Repository](./SB11RestController/src/main/java/com/example/demo/Domain/Common/Repository/BookRestRepository.java)
    - [도서 서비스](./SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestService.java)
    - [도서 서비스 구현](./SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestServiceImpl.java)
    - [도서 REST 컨트롤러](./SB11RestController/src/main/java/com/example/demo/Controller/BookRestController.java)
    - [XHR 화면](./SB11RestController/src/main/resources/templates/book/rest/xhr.html)
    - [fetch 화면](./SB11RestController/src/main/resources/templates/book/rest/fetch.html)
    - [jQuery 화면](./SB11RestController/src/main/resources/templates/book/rest/ajax.html)
    - [axios 화면](./SB11RestController/src/main/resources/templates/book/rest/axios.html)
    - [오류 화면](./SB11RestController/src/main/resources/templates/book/error.html)

### SB12RestfulApi
> 외부 API 연동

#### 외부 API 연동
- [External Api 이론](./Theory/12ExternalApi.md)
    - [application.properties](./SB12RestfulApi/src/main/resources/application.properties)
    - [build.gradle](./SB12RestfulApi/build.gradle)
    - [기상청 날씨](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData01Controller.java)
    - [버스 도착](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData02Controller.java)
    - [돌발 상황](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData03Controller.java)
    - [OpenWeatherMap](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C02OpenWeatherMap/OpenWeatherMapController.java)
    - [날씨 화면](./SB12RestfulApi/src/main/resources/templates/OpenWeather/index.html)
    - [카카오 로그인](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoLoginController.java)
    - [네이버 로그인](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverLoginController.java)
    - [네이버 검색](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverSearchController.java)
    - [구글 로그인](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleLoginController.java)
    - [깃허브 로그인](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/GithubAPI/GithubLoginController.java)
    - [카카오 결과 화면](./SB12RestfulApi/src/main/resources/templates/Kakao/main.html)
    - [카카오 메시지 화면](./SB12RestfulApi/src/main/resources/templates/Kakao/message.html)
    - [네이버 결과 화면](./SB12RestfulApi/src/main/resources/templates/Naver/main.html)
    - [구글 결과 화면](./SB12RestfulApi/src/main/resources/templates/google/index.html)
    - [카카오페이](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoPayController.java)
    - [포트원](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C06Portone/PortoneController.java)
    - [토스페이먼츠](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C09TossPayments/TossPaymentsController.java)
    - [포트원 화면](./SB12RestfulApi/src/main/resources/templates/Portone/index.html)
    - [솔라피 문자](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C07CollSMS/CoolSmsController.java)
    - [구글 메일](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleMailAPIController.java)
    - [구글 캘린더](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleCalendarController.java)
    - [캘린더 화면 컨트롤러](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/FullCalendarController.java)
    - [캘린더 화면](./SB12RestfulApi/src/main/resources/templates/google/cal.html)
    - [토큰 엔티티](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmToken.java)
    - [토큰 Repository](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenRepository.java)
    - [토큰 등록](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenController.java)
    - [발송 서비스](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmService.java)
    - [테스트 발송](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTestController.java)
    - [Firebase 초기화](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FirebaseInitializer.java)
    - [화면 컨트롤러](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmViewController.java)
    - [터널](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTunnelController.java)
    - [수신 화면](./SB12RestfulApi/src/main/resources/templates/fcm/receive.html)
    - [발송 화면](./SB12RestfulApi/src/main/resources/templates/fcm/send.html)
    - [주소 검색](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/DaumAddress/AddressController.java)
    - [카카오 지도](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoMapController.java)
    - [카카오 채널](./SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoChannelController.java)
    - [지도 화면](./SB12RestfulApi/src/main/resources/templates/Kakao/map.html)
    - [채널 화면](./SB12RestfulApi/src/main/resources/templates/Kakao/channel.html)
    - [지오코더 예제](./SB12RestfulApi/GeocoderMap/index.html)

### SB13FileUpDown
> 파일 업로드와 다운로드

#### 파일 업로드와 다운로드
- [File Up Down 이론](./Theory/13FileUpDown.md)
    - [업로드 화면](./SB13FileUpDown/src/main/resources/templates/file/upload.html)
    - [웹 MVC 설정](./SB13FileUpDown/src/main/java/com/example/demo/Config/WebMvcConfig.java)
    - [application.properties](./SB13FileUpDown/src/main/resources/application.properties)
    - [build.gradle](./SB13FileUpDown/build.gradle)
    - [시작 클래스](./SB13FileUpDown/src/main/java/com/example/demo/DemoApplication.java)
    - [컨텍스트 테스트](./SB13FileUpDown/src/test/java/com/example/demo/DemoApplicationTests.java)
    - [파일 컨트롤러](./SB13FileUpDown/src/main/java/com/example/demo/Controller/FileUpDownloadController.java)
    - [파일 DTO](./SB13FileUpDown/src/main/java/com/example/demo/Dtos/FileDTO.java)
    - [파일 목록 화면](./SB13FileUpDown/src/main/resources/templates/file/list.html)
    - [공통 스타일](./SB13FileUpDown/src/main/resources/css/common.css)

### SB14Aop
> AOP

#### AOP로 공통 기능 분리
- [Aop 이론](./Theory/14Aop.md)
    - [build.gradle](./SB14Aop/build.gradle)
    - [로깅 Aspect](./SB14Aop/src/main/java/com/example/demo/Aop/LoggingAspect.java)
    - [AOP 테스트 서비스](./SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/AopTestService.java)
    - [AOP 테스트](./SB14Aop/src/test/java/com/example/demo/Domain/Common/Service/AopTestServiceTest.java)
    - [메모 서비스](./SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java)
    - [메모 컨트롤러](./SB14Aop/src/main/java/com/example/demo/Controller/MemoController.java)

### SB15Interceptor
> 필터와 인터셉터

#### 인터셉터로 요청 가로채기
- [Interceptor 이론](./Theory/15Interceptor.md)
    - [메모 필터](./SB15Interceptor/src/main/java/com/example/demo/Filter/MemoFilter.java)
    - [필터 등록 설정](./SB15Interceptor/src/main/java/com/example/demo/Config/FilterConfig.java)
    - [메모 인터셉터](./SB15Interceptor/src/main/java/com/example/demo/Interceptor/MemoInterceptor.java)
    - [웹 MVC 설정](./SB15Interceptor/src/main/java/com/example/demo/Config/WebMvcConfig.java)
    - [메모 컨트롤러](./SB15Interceptor/src/main/java/com/example/demo/Controller/MemoController.java)
    - [build.gradle](./SB15Interceptor/build.gradle)

### SB16Scheduled
> 스케줄러

#### 스케줄러로 정해진 작업 실행
- [Scheduled 이론](./Theory/16Scheduled.md)
    - [스케줄 작업](./SB16Scheduled/src/main/java/com/example/demo/Scheduled/ScheduledTasks.java)
    - [시작 클래스](./SB16Scheduled/src/main/java/com/example/demo/DemoApplication.java)
    - [build.gradle](./SB16Scheduled/build.gradle)

### SB17Listener
> 이벤트 리스너

#### 이벤트와 리스너
- [Listener 이론](./Theory/17Listener.md)
    - [컨텍스트 갱신 리스너](./SB17Listener/src/main/java/com/example/demo/Listener/C01CustomContextRefreshedListener.java)
    - [요청 처리 완료 리스너](./SB17Listener/src/main/java/com/example/demo/Listener/C02RequestHandledEventListener.java)
    - [웹 MVC 설정](./SB17Listener/src/main/java/com/example/demo/Config/WebMvcConfig.java)
    - [메모 등록 이벤트](./SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEvent.java)
    - [메모 등록 리스너](./SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEventListener.java)
    - [메모 서비스 구현](./SB17Listener/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java)
    - [인터셉터](./SB17Listener/src/main/java/com/example/demo/Interceptor/MemoInterceptor.java)
    - [필터](./SB17Listener/src/main/java/com/example/demo/Filter/MemoFilter.java)
    - [필터 등록](./SB17Listener/src/main/java/com/example/demo/Config/FilterConfig.java)
    - [build.gradle](./SB17Listener/build.gradle)

### SB18HandlerMapping
> 핸들러 매핑

#### 핸들러 매핑
- [Handler Mapping 이론](./Theory/18HandlerMapping.md)
    - [사용자 정의 핸들러](./SB18HandlerMapping/src/main/java/com/example/demo/Handler/CustomHandler.java)
    - [웹 MVC 설정](./SB18HandlerMapping/src/main/java/com/example/demo/Config/WebMvcConfig.java)
    - [요청 매핑용 핸들러](./SB18HandlerMapping/src/main/java/com/example/demo/Handler/RequestCustomHandler.java)
    - [이벤트 리스너](./SB18HandlerMapping/src/main/java/com/example/demo/Listener/MemoAddEventListener.java)
    - [build.gradle](./SB18HandlerMapping/build.gradle)

### SB22Batch
> 배치

#### 배치로 대량 처리
- [Batch 이론](./Theory/22Batch.md)
    - [build.gradle](./SB22Batch/build.gradle)
    - [application.properties](./SB22Batch/src/main/resources/application.properties)
    - [배치 설정](./SB22Batch/src/main/java/com/example/demo/Batch/BatchConfig.java)
    - [배치 스케줄](./SB22Batch/src/main/java/com/example/demo/Scheduled/BatchScheduled.java)
    - [스케줄 작업](./SB22Batch/src/main/java/com/example/demo/Scheduled/ScheduledTasks.java)
    - [JPA 설정](./SB22Batch/src/main/java/com/example/demo/Config/JPAConfig.java)
    - [시작 클래스](./SB22Batch/src/main/java/com/example/demo/DemoApplication.java)

### SB23SwaggerUi
> Swagger UI

#### Swagger UI로 API 문서 만들기
- [Swagger Ui 이론](./Theory/23SwaggerUi.md)
    - [OpenAPI 설정](./SB23SwaggerUi/src/main/java/com/example/demo/config/OpenApiConfig.java)
    - [application.properties](./SB23SwaggerUi/src/main/resources/application.properties)
    - [build.gradle](./SB23SwaggerUi/build.gradle)
    - [사용자 컨트롤러](./SB23SwaggerUi/src/main/java/com/example/demo/controller/UserController.java)
    - [사용자 DTO](./SB23SwaggerUi/src/main/java/com/example/demo/dto/UserDto.java)

### SB24Properties
> 프로파일과 설정값

#### 설정 파일과 프로파일
- [Properties 이론](./Theory/24Properties.md)
    - [공통 설정](./SB24Properties/src/main/resources/application.properties)
    - [개발 설정](./SB24Properties/src/main/resources/application-dev.properties)
    - [운영 설정](./SB24Properties/src/main/resources/application-prod.properties)
    - [묶음 설정 클래스](./SB24Properties/src/main/java/com/example/demo/config/ApiProperties.java)
    - [설정 확인 컨트롤러](./SB24Properties/src/main/java/com/example/demo/controller/ConfigController.java)
    - [시작 클래스](./SB24Properties/src/main/java/com/example/demo/DemoApplication.java)

### SB19SecurityInit
> Spring Security 기본

#### 시큐리티 기초
- [Security Init 이론](./Theory/19SecurityInit.md)
    - [보안 설정](./SB19SecurityInit/src/main/java/com/example/demo/Config/SecurityConfig.java)
    - [build.gradle](./SB19SecurityInit/build.gradle)
    - [사용자 컨트롤러](./SB19SecurityInit/src/main/java/com/example/demo/Controller/UserController.java)
    - [로그인 화면](./SB19SecurityInit/src/main/resources/templates/login.html)
    - [회원가입 화면](./SB19SecurityInit/src/main/resources/templates/join.html)
    - [일반 사용자 화면](./SB19SecurityInit/src/main/resources/templates/user.html)
    - [매니저 화면](./SB19SecurityInit/src/main/resources/templates/manager.html)
    - [관리자 화면](./SB19SecurityInit/src/main/resources/templates/admin.html)
    - [홈 화면](./SB19SecurityInit/src/main/resources/templates/index.html)
    - [로그인 사용자 정보](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java)
    - [사용자 조회 서비스](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java)
    - [사용자 엔티티](./SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Entity/User.java)
    - [사용자 DTO](./SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java)
    - [사용자 Repository](./SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java)
    - [로그인 성공](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java)
    - [로그인 실패](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLoginFailureHandler.java)
    - [로그아웃](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutHandler.java)
    - [로그아웃 성공](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
    - [인증 진입점](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomAuthenticationEntryPoint.java)
    - [접근 거부](./SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomAccessDeniedHandler.java)

### SB19SecurityOauth2
> 소셜 로그인

#### OAuth2 소셜 로그인
- [Security Oauth2 이론](./Theory/19SecurityOauth2.md)
    - [application.properties](./SB19SecurityOauth2/src/main/resources/application.properties)
    - [build.gradle](./SB19SecurityOauth2/build.gradle)
    - [보안 설정](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/SecurityConfig.java)
    - [로그인 화면](./SB19SecurityOauth2/src/main/resources/templates/login.html)
    - [사용자 정보 규격](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/OAuth2UserInfo.java)
    - [카카오](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/KakaoUserInfo.java)
    - [네이버](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/NaverUserInfo.java)
    - [구글](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/GoogleUserInfo.java)
    - [소셜 로그인 서비스](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java)
    - [로그인 사용자 정보](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java)
    - [사용자 조회 서비스](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java)
    - [사용자 DTO](./SB19SecurityOauth2/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java)
    - [로그인 성공](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java)
    - [로그아웃 성공](./SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
    - [사용자 컨트롤러](./SB19SecurityOauth2/src/main/java/com/example/demo/Controller/UserController.java)
    - [일반 사용자 화면](./SB19SecurityOauth2/src/main/resources/templates/user.html)

### SB19SecurityJwt
> JWT 인증

#### JWT 인증
- [Security Jwt 이론](./Theory/19SecurityJwt.md)
    - [토큰 엔티티](./SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Entity/JwtToken.java)
    - [토큰 Repository](./SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Repository/JwtTokenRepository.java)
    - [토큰 정보](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/TokenInfo.java)
    - [토큰 설정](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java)
    - [토큰 제공자](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTTokenProvider.java)
    - [키 생성기](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/KeyGenerator.java)
    - [서명 키 엔티티](./SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Entity/Signature.java)
    - [서명 키 Repository](./SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Repository/SignatureRepository.java)
    - [build.gradle](./SB19SecurityJwt/build.gradle)
    - [토큰 인증 필터](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java)
    - [로그인 성공](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java)
    - [로그아웃](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutHandler.java)
    - [로그아웃 성공](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
    - [보안 설정](./SB19SecurityJwt/src/main/java/com/example/demo/Config/SecurityConfig.java)
    - [소셜 로그인 서비스](./SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java)
    - [application.properties](./SB19SecurityJwt/src/main/resources/application.properties)

### SB19SecurityRedis
> Redis 로 Refresh Token 관리

#### Redis로 Refresh Token 관리
- [Security Redis 이론](./Theory/19SecurityRedis.md)
    - [Redis 설정](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisConfig.java)
    - [Redis 설정값](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisProperties.java)
    - [build.gradle](./SB19SecurityRedis/build.gradle)
    - [application.properties](./SB19SecurityRedis/src/main/resources/application.properties)
    - [Redis 유틸](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisUtil.java)
    - [Redis 해시](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/Redis.java)
    - [인증 필터](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java)
    - [토큰 설정](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java)
    - [로그인 성공](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java)
    - [로그아웃 성공](./SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
