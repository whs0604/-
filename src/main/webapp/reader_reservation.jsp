<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.bean.Reservation" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的预约 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; min-height: 100vh; padding-top: 65px; }
        .header { position: fixed; top: 0; left: 0; right: 0; z-index: 1000; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 12px 40px; display: flex; justify-content: space-between; align-items: center; color: white; box-shadow: 0 2px 15px rgba(0,0,0,0.1); }
        .header h1 { color: white; font-size: 22px; }
        .nav { display: flex; gap: 8px; align-items: center; }
        .nav a { padding: 8px 16px; background: rgba(255,255,255,0.15); color: white; text-decoration: none; border-radius: 6px; font-size: 14px; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); position: relative; }
        .nav a:hover { background: rgba(255,255,255,0.25); transform: translateY(-1px); box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        .nav a.active { background: rgba(255,255,255,0.3); box-shadow: 0 2px 8px rgba(0,0,0,0.12); }
        .nav a.active::after { content: ''; position: absolute; bottom: -12px; left: 50%; transform: translateX(-50%); width: 0; height: 0; border-left: 8px solid transparent; border-right: 8px solid transparent; border-top: 8px solid rgba(255,255,255,0.3); }
        .container { max-width: 1200px; margin: 20px auto; padding: 0 20px; }
        .card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.08); }
        .card h2 { color: #333; margin-bottom: 20px; font-size: 20px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #f5f7ff; color: #667eea; font-weight: 600; }
        tr:hover { background: #fafbff; }
        .status-tag { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 12px; }
        .status-waiting { background: #fff3cd; color: #856404; }
        .status-ready { background: #d4edda; color: #155724; }
        .status-completed { background: #cce5ff; color: #004085; }
        .status-cancelled { background: #f5f5f5; color: #666; }
        .btn-cancel { background: #e74c3c; color: white; border: none; padding: 5px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-cancel:hover { opacity: 0.85; }
        .btn-borrow { background: #27ae60; color: white; border: none; padding: 5px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; font-weight: 600; }
        .btn-borrow:hover { background: #229954; }
        .empty-tip { text-align: center; color: #888; padding: 50px; }
        .alert { padding: 12px 20px; border-radius: 8px; margin-bottom: 15px; font-size: 14px; }
        .alert-success { background: #d4edda; color: #155724; border-left: 4px solid #28a745; }
        .alert-error { background: #f8d7da; color: #721c24; border-left: 4px solid #dc3545; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📅 预约管理</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" class="active">预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <% if (request.getAttribute("message") != null) { %>
            <div class="alert alert-success">✅ <%= request.getAttribute("message") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error">❌ <%= request.getAttribute("error") %></div>
        <% } %>
        <div class="card">
            <h2>📋 预约记录 (<%= reservations != null ? reservations.size() : 0 %>)</h2>
            <% if (reservations != null && !reservations.isEmpty()) { %>
                <table>
                    <thead><tr><th>图书名称</th><th>作者</th><th>预约时间</th><th>状态</th><th>操作</th></tr></thead>
                    <tbody>
                    <% for (Reservation r : reservations) {
                        String sCls = "status-waiting", sTxt = "等待管理员确认";
                        if ("confirmed".equals(r.getStatus())) { sCls = "status-ready"; sTxt = "✅ 可借阅"; }
                        else if ("cancelled".equals(r.getStatus())) { sCls = "status-cancelled"; sTxt = "已取消"; }
                        else if ("expired".equals(r.getStatus())) { sCls = "status-cancelled"; sTxt = "已过期"; }
                    %>
                    <tr>
                        <td><%= r.getBookTitle() != null ? r.getBookTitle() : "-" %></td>
                        <td><%= r.getBookAuthor() != null ? r.getBookAuthor() : "-" %></td>
                        <td><%= r.getRequestTime() != null ? sdf.format(r.getRequestTime()) : "-" %></td>
                        <td><span class="status-tag <%= sCls %>"><%= sTxt %></span></td>
                        <td>
                            <% if ("confirmed".equals(r.getStatus())) { %>
                                <button class="btn-borrow" onclick="confirmBorrow(<%= r.getId() %>)">📖 确认借阅</button>
                            <% } %>
                            <% if ("pending".equals(r.getStatus())) { %>
                                <button class="btn-cancel" onclick="cancelReservation(<%= r.getId() %>)">取消预约</button>
                            <% } %>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            <% } else { %>
                <div class="empty-tip">暂无预约记录。<a href="<%= request.getContextPath() %>/book/list" style="color:#667eea;">去浏览图书</a></div>
            <% } %>
        </div>
    </div>

    <script>
        function cancelReservation(id) {
            if (confirm("确认取消这个预约吗？")) {
                var form = document.createElement('form');
                form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/reservation';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='cancel';
                var in2 = document.createElement('input'); in2.type='hidden'; in2.name='reservationId'; in2.value=id;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form); form.submit();
            }
        }
        function confirmBorrow(reservationId) {
            if (confirm("确认借阅此书？")) {
                var form = document.createElement('form');
                form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/reservation';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='confirm_borrow';
                var in2 = document.createElement('input'); in2.type='hidden'; in2.name='reservationId'; in2.value=reservationId;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form); form.submit();
            }
        }
    </script>
</body>
</html>




