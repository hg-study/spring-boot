<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 화면 : PAGE : /memo/add --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Home</title>
</head>
<body>
<h1>
    PAGE : /memo/add
</h1>

    <form action="/memo/add" method="POST">
        <div>
            <label>아이디</label> &nbsp;&nbsp;
            <input name="id" /> <span style="font-size:.8rem;">${id}</span>
        </div>
        <div>
            <label>제목</label>
            <input name="title" /> <span style="font-size:.8rem;">${title}</span>
        </div>
        <div>
            <label>작성자</label>
            <input name="writer" /> <span style="font-size:.8rem;">${writer}</span>
        </div>
        <div>
            <label>내용</label>
            <textarea name="text"></textarea> <span style="font-size:.8rem;">${text}</span>
        </div>
        <div>
            <label>작성일</label>
            <input type ="datetime-local" name="createAt" /> <span style="font-size:.8rem;">${createAt}</span>
        </div>
        <div>
            <label>CUSTOM DATABINDER용 TEST</label>
            <input type ="text" name="customData" placeHolder="yyyy~MM~dd로 입력하세요."/> <span style="font-size:.8rem;">${customData}</span>
        </div>
        <div>
            <input type= "submit" value= "저장" /> <span style="font-size:.8rem;">${submit}</span>
        </div>

    </form>


</body>
</html>
