<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.bean.Notification" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>消息通知 - 图书馆管理系统</title>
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
        .card h2 { color: #333; margin-bottom: 15px; font-size: 20px; display: flex; justify-content: space-between; align-items: center; }
        .toolbar { margin-bottom: 20px; }
        .btn-mark-all { background: #667eea; color: white; border: none; padding: 8px 18px; border-radius: 6px; cursor: pointer; font-size: 13px; }
        .btn-mark-all:hover { opacity: 0.85; }
        .notif-list { display: flex; flex-direction: column; gap: 12px; }
        .notif-item { padding: 16px 20px; border-left: 4px solid #667eea; background: #f8f9ff; border-radius: 8px; transition: all 0.3s; }
        .notif-item.unread { background: #fff8e1; border-left-color: #f39c12; }
        .notif-item:hover { box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
        .notif-title { font-size: 15px; color: #333; font-weight: 600; margin-bottom: 6px; }
        .notif-content { font-size: 14px; color: #555; line-height: 1.6; margin-bottom: 6px; }
        .notif-footer { display: flex; justify-content: space-between; align-items: center; }
        .notif-time { font-size: 12px; color: #999; }
        .notif-actions { display: flex; gap: 10px; }
        .btn-read { background: #3498db; color: white; border: none; padding: 4px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-del { background: #e74c3c; color: white; border: none; padding: 4px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .empty-tip { text-align: center; color: #888; padding: 50px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>🔔 消息通知</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/notification" class="active">消息通知</a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="card">
            <h2>📬 所有消息 (<%= notifications != null ? notifications.size() : 0 %>)
                <% if (notifications != null && notifications.stream().anyMatch(n -> Boolean.TRUE.equals(n.getIsRead()) == false) ) { %>
                    <button class="btn-mark-all" onclick="markAllAsRead()">全部标记为已读</button>
                <% } %>
            </h2>
            <% if (notifications != null && !notifications.isEmpty()) { %>
                <div class="notif-list">
                <% for (Notification n : notifications) {
                    boolean unread = n.getIsRead() == null || !n.getIsRead();
                %>
                    <div class="notif-item <%= unread ? "unread" : "" %>">
                        <div class="notif-title"><%= n.getTitle() %></div>
                        <div class="notif-content"><%= n.getContent() %></div>
                        <div class="notif-footer">
                            <span class="notif-time"><%= n.getCreateTime() != null ? sdf.format(n.getCreateTime()) : "" %></span>
                            <div class="notif-actions">
                                <% if (unread) { %>
                                    <button class="btn-read" onclick="markAsRead(<%= n.getId() %>)">标记已读</button>
                                <% } %>
                                <button class="btn-del" onclick="deleteNotif(<%= n.getId() %>)">删除</button>
                            </div>
                        </div>
                    </div>
                <% } %>
                </div>
            <% } else { %>
                <div class="empty-tip">暂无消息通知</div>
            <% } %>
        </div>
    </div>

    <script>
        function markAsRead(id) {
            var form = document.createElement('form');
            form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/notification';
            var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='markOne';
            var in2 = document.createElement('input'); in2.type='hidden'; in2.name='id'; in2.value=id;
            form.appendChild(in1); form.appendChild(in2);
            document.body.appendChild(form); form.submit();
        }
        function markAllAsRead() {
            if(confirm("确认全部标记为已读？")) {
                var form = document.createElement('form');
                form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/notification';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='markAll';
                form.appendChild(in1);
                document.body.appendChild(form); form.submit();
            }
        }
        function deleteNotif(id) {
            if(confirm("确认删除这条消息？")) {
                var form = document.createElement('form');
                form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/notification';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='delete';
                var in2 = document.createElement('input'); in2.type='hidden'; in2.name='id'; in2.value=id;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form); form.submit();
            }
        }
    </script>
</body>
</html>




