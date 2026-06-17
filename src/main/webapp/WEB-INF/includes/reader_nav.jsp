<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.dao.NotificationDAO" %>
<%@ page import="com.example.until.DBUtil" %>
<%@ page import="com.example.bean.Notification" %>
<%@ page import="java.util.List" %>
<%
    String currentUri = request.getRequestURI();
    Reader reader = (Reader) session.getAttribute("reader");
    String readerName = reader != null ? reader.getName() : "";
    int unreadCount = 0;
    if (reader != null) {
        try {
            NotificationDAO dao = new NotificationDAO();
            unreadCount = dao.countUnread(reader.getId());
        } catch (Exception e) {
            // ignore
        }
    }
%>
<div class="unified-header">
    <h1>📚 图书馆管理系统</h1>
    <div class="unified-nav">
        <a href="<%= request.getContextPath() %>/reader/home" class="<%= currentUri.contains("reader/home") ? "active" : "" %>">🏠 读者中心</a>
        <a href="<%= request.getContextPath() %>/book/list" class="<%= currentUri.contains("book/list") || currentUri.contains("book/detail") ? "active" : "" %>">📖 图书列表</a>
        <a href="<%= request.getContextPath() %>/reader/favorite" class="<%= currentUri.contains("reader/favorite") ? "active" : "" %>">⭐ 我的收藏</a>
        <a href="<%= request.getContextPath() %>/reader/reservation" class="<%= currentUri.contains("reader/reservation") ? "active" : "" %>">📅 预约管理</a>
        <a href="<%= request.getContextPath() %>/reader/review" class="<%= currentUri.contains("reader/review") ? "active" : "" %>">📝 我的评论</a>
        <a href="<%= request.getContextPath() %>/reader/ai" class="nav-ai <%= currentUri.contains("reader/ai") ? "active" : "" %>">🤖 AI助手</a>
        <a href="<%= request.getContextPath() %>/reader/notification" class="<%= currentUri.contains("reader/notification") ? "active" : "" %>">
            🔔 消息<% if (unreadCount > 0) { %><span class="badge"><%= unreadCount %></span><% } %>
        </a>
        <a href="<%= request.getContextPath() %>/reader/profile" class="<%= currentUri.contains("reader/profile") ? "active" : "" %>">👤 个人资料</a>
        <span class="user-info">欢迎，<%= readerName %></span>
        <a href="<%= request.getContextPath() %>/logout" class="nav-logout">退出登录</a>
    </div>
</div>
