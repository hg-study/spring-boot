# Security Redis

- [Redis](#redis)
- [왜 Refresh Token을 Redis에 두는가](#왜-refresh-token을-redis에-두는가)
- [의존성과 설정](#의존성과-설정)
- [저장과 조회](#저장과-조회)
- [재발급 흐름](#재발급-흐름)

<br>

---

### Redis

> Redis는 메모리에 키-값 형태로 데이터를 저장하는 저장소이다. 디스크 DB보다 훨씬 빠르고, 저장할 때 만료 시간(TTL)을 지정하면 시간이 지나 자동으로 삭제된다. 캐시, 세션 저장, 토큰 보관, 인증 번호 보관처럼 짧게 쓰고 사라져도 되는 데이터에 알맞다.

---

### 왜 Refresh Token을 Redis에 두는가

> Refresh Token은 정해진 시간이 지나면 못 쓰게 되는 데이터인데, DB에 저장하면 만료된 기록을 직접 지워야 하고 요청마다 DB를 조회해 느리다. Redis에 만료 시간과 함께 저장하면 시간이 되면 알아서 사라지고 조회도 빠르다. 로그아웃하면 키를 삭제해 재발급을 바로 막을 수 있다.

---

### 의존성과 설정

> `spring-boot-starter-data-redis`와 `spring-session-data-redis`를 추가하고, `RedisConnectionFactory`(Lettuce 클라이언트)와 `RedisTemplate`(키와 값을 문자열로 직렬화)을 Bean으로 등록한다. Redis 서버 주소는 `application.properties`의 `spring.redis.host`, `port`로 지정한다. 로컬에서는 Docker로 `docker run -p 6379:6379 redis`처럼 실행해 확인한다.

<br>

- 예제 코드: [Redis 설정](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisConfig.java), [Redis 설정값](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisProperties.java), [build.gradle](../SB19SecurityRedis/build.gradle), [application.properties](../SB19SecurityRedis/src/main/resources/application.properties)

---

### 저장과 조회

> `RedisTemplate.opsForValue()`로 문자열 값을 저장하고 조회한다. `set(key, value, 시간, 단위)`로 저장하면 그 시간 뒤에 자동 삭제된다. 키는 `RT:사용자명`처럼 접두어를 붙여 용도를 구분한다. 반복되는 호출은 `RedisUtil`로 감싸 저장, 조회, 삭제, 만료 지정, 키 존재 확인 메서드를 만들었다.

<br>

```java
redisTemplate.opsForValue().set("RT:user1", refreshToken, 120, TimeUnit.SECONDS);
String token = redisTemplate.opsForValue().get("RT:user1");
redisTemplate.delete("RT:user1");
```

<br>

- 예제 코드: [Redis 유틸](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisUtil.java), [Redis 해시](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/Redis.java)

---

### 재발급 흐름

> 로그인 성공 핸들러가 Access Token을 쿠키로 내려 주고, Refresh Token은 `RT:사용자명` 키로 Redis에 저장하며, 어떤 키를 조회할지 알도록 사용자명을 쿠키(`username`)로 내려 준다. 인증 필터는 Access Token이 만료되었거나 쿠키가 사라진 요청에서 사용자명 쿠키로 Redis의 Refresh Token을 찾는다. 유효하면 Access Token을 재발급하고, 만료되었으면 쿠키를 지우고 Redis 키도 지운다. 로그아웃하면 Redis 키와 쿠키를 모두 삭제한다. 만료 시간은 테스트하기 쉽게 Access Token 1분, Refresh Token 2분으로 짧게 두었다.

<br>

- 예제 코드: [인증 필터](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java), [토큰 설정](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java), [로그인 성공](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃 성공](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
