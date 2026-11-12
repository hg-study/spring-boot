package com.example.demo.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// =======================================
// 업무 예외
// 잘못된 요청 값을 알리는 사용자 정의 예외
// =======================================

// RuntimeException 을 상속한 사용자 정의 예외. 던지는 쪽에서 try-catch 나 throws 를 쓰지 않아도 됨
// @ResponseStatus : 이 예외가 처리되지 않고 나가면 응답의 HTTP 상태코드를 400(Bad Request)으로 정함
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MyBizException extends RuntimeException {

    public MyBizException(String message) {
        super(message);
    }
}
