<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reservation" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Admin admin = (Admin) session.getAttribute("admin");
    if (admin == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    String currentStatus = (String) request.getAttribute("currentStatus");
    if (currentStatus == null) currentStatus = "all";
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>预约管理 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; min-height: 100vh; padding-top: 65px; }
        .header { position: fixed; top: 0; left: 0; right: 0; z-index: 1000; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 12px 40px; display: flex; justify-content: space-between; align-items: center; color: white; box-shadow: 0 2px 15px rgba(0,0,0,0.1); }
        .header h1 { color: white; font-size: 22px; }
        .nav { display: flex; gap: 10px; align-items: center; }
        .nav a { padding: 8px 16px; background: rgba(255,255,255,0.15); color: white; text-decoration: none; border-radius: 6px; font-size: 14px; transition: all 0.3s ease; }
        .nav a:hover { background: rgba(255,255,255,0.25); }
        .nav a.active { background: rgba(255,255,255,0.3); }
        .container { max-width: 1400px; margin: 20px auto; padding: 0 20px; }
        .alert { padding: 12px 20px; border-radius: 8px; margin-bottom: 15px; font-size: 14px; }
        .alert-success { background: #d4edda; color: #155724; border-left: 4px solid #28a745; }
        .alert-error { background: #f8d7da; color: #721c24; border-left: 4px solid #dc3545; }
        .filter-bar { background: white; padding: 20px; border-radius: 12px; margin-bottom: 15px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); display: flex; gap: 10px; align-items: center; }
        .filter-bar span { color: #555; font-weight: 600; }
        .filter-bar a { padding: 8px 16px; background: #f5f5f5; color: #333; text-decoration: none; border-radius: 6px; font-size: 14px; }
        .filter-bar a:hover { background: #667eea; color: white; }
        .filter-bar a.active { background: #667eea; color: white; }
        .card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.08); }
        .card h2 { color: #333; margin-bottom: 20px; font-size: 20px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #f5f7ff; color: #667eea; font-weight: 600; font-size: 13px; }
        tr:hover { background: #fafbff; }
        .status-tag { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 12px; }
        .status-waiting { background: #fff3cd; color: #856404; }
        .status-ready { background: #d4edda; color: #155724; }
        .status-completed { background: #cce5ff; color: #004085; }
        .status-cancelled { background: #f5f5f5; color: #666; }
        .btn { border: none; padding: 6px 14px; border-radius: 4px; cursor: pointer; font-size: 12px; margin-right: 5px; color: white; }
        .btn-approve { background: #27ae60; }
        .btn-approve:hover { background: #229954; }
        .btn-reject { background: #e74c3c; }
        .btn-reject:hover { background: #c0392b; }
        .btn-complete { background: #3498db; }
        .btn-complete:hover { background: #2980b9; }
        .btn-disabled { background: #ccc; cursor: not-allowed; }
        .empty-tip { text-align: center; color: #888; padding: 50px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📅 预约管理</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/book/list" >图书管理</a>
            <a href="<%= request.getContextPath() %>/admin/manage" >管理员管理</a>
            <a href="<%= request.getContextPath() %>/reader/manage" >读者管理</a>
            <a href="<%= request.getContextPath() %>/borrow/records" >借阅记录</a>
            <a href="<%= request.getContextPath() %>/admin/reservation" class="active">预约管理</a>
            <a href="<%= request.getContextPath() %>/admin/ai"  style="background: rgba(34,197,94,0.8);">🤖 AI助手</a>
            <span>欢迎，<%= admin.getRealName() %></span>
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

        <div class="filter-bar">
            <span>📌 状态筛选：</span>
            <a href="<%= request.getContextPath() %>/admin/reservation" class="<%= "all".equals(currentStatus) ? "active" : "" %>">全部</a>
            <a href="<%= request.getContextPath() %>/admin/reservation?status=pending" class="<%= "pending".equals(currentStatus) ? "active" : "" %>">⏳ 待处理</a>
            <a href="<%= request.getContextPath() %>/admin/reservation?status=confirmed" class="<%= "confirmed".equals(currentStatus) ? "active" : "" %>">✅ 已确认</a>
            <a href="<%= request.getContextPath() %>/admin/reservation?status=cancelled" class="<%= "cancelled".equals(currentStatus) ? "active" : "" %>">❌ 已取消</a>
        </div>

        <div class="card">
            <h2>📋 预约记录 (<%= reservations != null ? reservations.size() : 0 %>)</h2>
            <% if (reservations != null && !reservations.isEmpty()) { %>
                <table>
                    <thead>
                        <tr>
                            <th>预约ID</th>
                            <th>读者</th>
                            <th>图书名称</th>
                            <th>作者</th>
                            <th>预约时间</th>
                            <th>状态</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                    <%
                        for (Reservation r : reservations) {
                            String sCls = "status-waiting", sTxt = "⏳ 待处理";
                            if ("confirmed".equals(r.getStatus())) { sCls = "status-ready"; sTxt = "✅ 已确认"; }
                            else if ("cancelled".equals(r.getStatus())) { sCls = "status-cancelled"; sTxt = "❌ 已取消"; }
                    %>
                    <tr>
                        <td>#<%= r.getId() %></td>
                        <td><%= r.getReaderName() != null ? r.getReaderName() : "读者" + r.getReaderId() %></td>
                        <td><strong><%= r.getBookTitle() != null ? r.getBookTitle() : "-" %></strong></td>
                        <td><%= r.getBookAuthor() != null ? r.getBookAuthor() : "-" %></td>
                        <td><%= r.getRequestTime() != null ? sdf.format(r.getRequestTime()) : "-" %></td>
                        <td><span class="status-tag <%= sCls %>"><%= sTxt %></span></td>
                        <td>
                            <% if ("pending".equals(r.getStatus())) { %>
                                <button class="btn btn-approve" onclick="handleReservation(<%= r.getId() %>, 'approve')">✓ 确认预约</button>
                                <button class="btn btn-reject" onclick="handleReservation(<%= r.getId() %>, 'reject')">✗ 拒绝</button>
                            <% } else if ("confirmed".equals(r.getStatus())) { %>
                                <span style="color:#888;font-size:12px;">等待读者确认借阅</span>
                            <% } else if ("cancelled".equals(r.getStatus())) { %>
                                <span style="color:#888;font-size:12px;">-</span>
                            <% } %>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            <% } else { %>
                <div class="empty-tip">暂无预约记录</div>
            <% } %>
        </div>
    </div>

    <script>
        function handleReservation(reservationId, action) {
            var actionText = action === 'approve' ? '确认' : '拒绝';
            if (confirm("确认" + actionText + "这个预约？")) {
                var form = document.createElement('form');
                form.method = 'POST';
                form.action = '<%= request.getContextPath() %>/admin/reservation';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value=action;
                var in2 = document.createElement('input'); in2.type='hidden'; in2.name='reservationId'; in2.value=reservationId;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form);
                form.submit();
            }
        }
    </script>
</body>
</html>



