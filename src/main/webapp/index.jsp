<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reader" %>
<%
    Admin admin = (Admin) session.getAttribute("admin");
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader != null) {
        response.sendRedirect(request.getContextPath() + "/reader/home");
    } else if (admin != null) {
        response.sendRedirect(request.getContextPath() + "/book/list");
    } else {
        response.sendRedirect(request.getContextPath() + "/login");
    }
%>

