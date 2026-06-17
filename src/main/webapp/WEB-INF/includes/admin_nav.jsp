<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reader" %>
<%
    String currentUri = request.getRequestURI();
    Admin admin = (Admin) session.getAttribute("admin");
    String adminName = admin != null ? admin.getRealName() : "";
%>
<div class="unified-header">
    <h1>📚 图书馆管理系统</h1>
    <div class="unified-nav">
        <a href="<%= request.getContextPath() %>/book/list" class="<%= currentUri.contains("book/list") ? "active" : "" %>">📖 图书管理</a>
        <a href="<%= request.getContextPath() %>/admin/manage" class="<%= currentUri.contains("admin/manage") ? "active" : "" %>">👨‍💼 管理员管理</a>
        <a href="<%= request.getContextPath() %>/reader/manage" class="<%= currentUri.contains("reader/manage") ? "active" : "" %>">👥 读者管理</a>
        <a href="<%= request.getContextPath() %>/borrow/records" class="<%= currentUri.contains("borrow/records") ? "active" : "" %>">📋 借阅记录</a>
        <a href="<%= request.getContextPath() %>/admin/reservation" class="<%= currentUri.contains("admin/reservation") ? "active" : "" %>">📅 预约管理</a>
        <a href="<%= request.getContextPath() %>/admin/ai" class="nav-ai <%= currentUri.contains("admin/ai") ? "active" : "" %>">🤖 AI助手</a>
        <span class="user-info">欢迎，<%= adminName %></span>
        <a href="<%= request.getContextPath() %>/logout" class="nav-logout">退出登录</a>
    </div>
</div>
