<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%--
=======================================
나눗셈 폼
div 가 0 이면 예외가 발생해 오류 화면으로 이동
=======================================
--%>
<html>
<head>
    <title>EX 나눗셈</title>
</head>
<body>
<h1>[EX06] 나눗셈 계산</h1>

<form action="/ex/calc" method="post">
    <input name="num" /> / <input name="div" />
    <button type="submit">계산</button>
</form>

<p>결과 : ${result}</p>
</body>
</html>
