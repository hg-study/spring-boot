# Security Redis

- [Redis](#redis)
- [Redis에 Refresh Token 저장](#redis에-refresh-token-저장)
- [의존성과 설정](#의존성과-설정)
- [저장과 조회](#저장과-조회)
- [재발급 흐름](#재발급-흐름)

<br>

---

### Redis

> Redis는 메모리에 키와 값을 저장하는 저장소이며 만료 시간(TTL)을 줄 수 있다.

캐시, 세션, 토큰, 인증 번호에 쓴다.

---

### Redis에 Refresh Token 저장

> Refresh Token을 Redis에 만료 시간과 함께 저장하면 자동으로 삭제되고 조회가 빠르다.

로그아웃하면 키를 지운다.

---

### 의존성과 설정

> `spring-boot-starter-data-redis`, `spring-session-data-redis`를 추가한다.

`RedisConnectionFactory`(Lettuce)와 `RedisTemplate`을 등록하고 `spring.redis.host`, `port`를 정한다. 로컬은 `docker run -p 6379:6379 redis`다.

<br>

- 예제 코드: [Redis 설정](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisConfig.java), [Redis 설정값](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/redis/RedisProperties.java), [build.gradle](../SB19SecurityRedis/build.gradle), [application.properties](../SB19SecurityRedis/src/main/resources/application.properties)

---

### 저장과 조회

> `opsForValue()`의 `set(key, value, 시간, 단위)`로 저장한다.

키는 `RT:사용자명`이며 반복 호출은 `RedisUtil`에 모은다.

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

> Refresh Token은 `RT:사용자명`으로 Redis에, 사용자명은 `username` 쿠키에 둔다.

- Access Token이 만료되면 Redis의 Refresh Token으로 재발급한다.
- Refresh Token이 만료되거나 로그아웃하면 쿠키와 키를 지운다.
- 만료 시간은 테스트용으로 1분과 2분이다.

<br>

- 예제 코드: [인증 필터](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java), [토큰 설정](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java), [로그인 성공](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃 성공](../SB19SecurityRedis/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)
