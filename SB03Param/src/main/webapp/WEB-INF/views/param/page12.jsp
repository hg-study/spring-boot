<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 화면 : /param/p12 PAGE --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Home</title>
</head>
<body>
<h1>
    /param/p12 PAGE
</h1>

<P>

    ${dto} <br>
    ${dto.name} <br>
    ${dto.age} <br>
    ${dto.addr} <br>
    ${now} <br>

</P>
</body>
</html>
