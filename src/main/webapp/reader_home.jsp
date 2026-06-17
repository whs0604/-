<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.bean.BorrowRecord" %>
<%@ page import="com.example.bean.Notification" %>
<%@ page import="com.example.dao.BorrowRecordDAO" %>
<%@ page import="com.example.dao.NotificationDAO" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    NotificationDAO notificationDAO = new NotificationDAO();
    List<BorrowRecord> records = borrowRecordDAO.listByReaderId(reader.getId());
    int borrowingCount = borrowRecordDAO.countBorrowingByReaderId(reader.getId());
    int unreadCount = notificationDAO.countUnread(reader.getId());
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>读者中心 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: #f5f7fa;
            min-height: 100vh;
            padding-top: 65px;
        }
        .header {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            z-index: 1000;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            padding: 12px 40px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            color: white;
            box-shadow: 0 2px 15px rgba(0,0,0,0.1);
        }
        .header h1 { color: white; font-size: 22px; }
        .nav { display: flex; gap: 8px; align-items: center; }
        .nav a {
            padding: 8px 16px;
            background: rgba(255,255,255,0.15);
            color: white;
            text-decoration: none;
            border-radius: 6px;
            font-size: 14px;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            position: relative;
        }
        .nav a:hover { 
            background: rgba(255,255,255,0.25); 
            transform: translateY(-1px);
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        }
        .nav a.active { 
            background: rgba(255,255,255,0.3); 
            box-shadow: 0 2px 8px rgba(0,0,0,0.12);
        }
        .nav a.active::after {
            content: '';
            position: absolute;
            bottom: -12px;
            left: 50%;
            transform: translateX(-50%);
            width: 0;
            height: 0;
            border-left: 8px solid transparent;
            border-right: 8px solid transparent;
            border-top: 8px solid rgba(255,255,255,0.3);
        }
        .nav .notification-btn {
            position: relative;
        }
        .badge {
            position: absolute;
            top: -5px;
            right: -5px;
            background: #e74c3c;
            color: white;
            border-radius: 10px;
            padding: 2px 6px;
            font-size: 11px;
            min-width: 18px;
            text-align: center;
        }
        .container {
            max-width: 1200px;
            margin: 20px auto;
            padding: 0 20px;
        }
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 25px;
        }
        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.08);
            text-align: center;
            transition: transform 0.3s;
        }
        .stat-card:hover { transform: translateY(-3px); }
        .stat-card .num {
            font-size: 36px;
            font-weight: bold;
            color: #667eea;
        }
        .stat-card .label {
            color: #666;
            font-size: 14px;
            margin-top: 8px;
        }
        .welcome-card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.08);
            margin-bottom: 25px;
        }
        .welcome-card h2 {
            color: #333;
            margin-bottom: 15px;
            font-size: 20px;
        }
        .welcome-card p { color: #666; line-height: 1.8; }
        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 15px;
            margin-top: 15px;
        }
        .info-item {
            background: #f5f7ff;
            padding: 15px;
            border-radius: 8px;
        }
        .info-item .lbl { color: #888; font-size: 13px; margin-bottom: 5px; }
        .info-item .val { color: #333; font-size: 16px; font-weight: 600; }
        .records-card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.08);
        }
        .records-card h2 { color: #333; margin-bottom: 15px; font-size: 20px; }
        .success-msg {
            background: #d4edda;
            color: #155724;
            padding: 12px 20px;
            border-radius: 6px;
            margin-bottom: 15px;
            border: 1px solid #c3e6cb;
        }
        table {
            width: 100%;
            border-collapse: collapse;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }
        th {
            background: #f5f7ff;
            color: #667eea;
            font-weight: 600;
        }
        tr:hover { background: #fafbff; }
        .status-tag {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 12px;
        }
        .status-borrowed { background: #fee; color: #e74c3c; }
        .status-returned { background: #efe; color: #27ae60; }
        .status-overdue { background: #fff5e6; color: #f39c12; }
        .action-btn {
            padding: 5px 12px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 12px;
            margin-right: 5px;
        }
        .btn-return { background: #27ae60; color: white; }
        .btn-renew { background: #3498db; color: white; }
        .btn-return:hover, .btn-renew:hover { opacity: 0.85; }
        .empty-tip { text-align: center; color: #888; padding: 30px; }
        .expected-time { font-size: 12px; color: #888; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📚 读者中心</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" class="active">读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/notification" class="notification-btn">
                消息
                <% if (unreadCount > 0) { %><span class="badge"><%= unreadCount %></span><% } %>
            </a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <% if ("borrow_success".equals(msg)) { %>
            <div class="success-msg">🎉 借阅成功！请按时归还图书。</div>
        <% } else if ("return_success".equals(msg)) { %>
            <div class="success-msg">✅ 归还成功！感谢您的配合。</div>
        <% } else if ("renew_success".equals(msg)) { %>
            <div class="success-msg">📅 续借成功！借阅时间已延长30天。</div>
        <% } %>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="num"><%= borrowingCount %></div>
                <div class="label">当前借阅中</div>
            </div>
            <div class="stat-card">
                <div class="num"><%= records.size() - borrowingCount %></div>
                <div class="label">历史已归还</div>
            </div>
            <div class="stat-card">
                <div class="num"><%= 5 - borrowingCount %></div>
                <div class="label">还可借阅</div>
            </div>
            <div class="stat-card">
                <div class="num"><%= unreadCount %></div>
                <div class="label">未读消息</div>
            </div>
        </div>

        <div class="welcome-card">
            <h2>👋 欢迎，<%= reader.getName() %></h2>
            <p>这是您的读者中心。您可以在这里查看借阅记录、管理个人资料和图书收藏。</p>
            <div class="info-grid">
                <div class="info-item">
                    <div class="lbl">读者编号</div>
                    <div class="val"><%= reader.getReaderNo() %></div>
                </div>
                <div class="info-item">
                    <div class="lbl">姓名</div>
                    <div class="val"><%= reader.getName() %></div>
                </div>
                <div class="info-item">
                    <div class="lbl">电话</div>
                    <div class="val"><%= reader.getPhone() != null ? reader.getPhone() : "-" %></div>
                </div>
                <div class="info-item">
                    <div class="lbl">账户状态</div>
                    <div class="val"><%= "active".equals(reader.getStatus()) ? "正常" : "禁用" %></div>
                </div>
            </div>
        </div>

        <div class="records-card">
            <h2>📖 我的借阅记录</h2>
            <% if (records != null && !records.isEmpty()) { %>
                <table>
                    <thead>
                        <tr>
                            <th>图书名称</th>
                            <th>借阅时间</th>
                            <th>预计归还</th>
                            <th>归还时间</th>
                            <th>续借次数</th>
                            <th>状态</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (BorrowRecord record : records) {
                            String statusClass = "status-returned";
                            String statusText = "已归还";
                            String actionHtml = "";
                            if ("borrowed".equals(record.getStatus())) {
                                statusClass = "status-borrowed";
                                statusText = "借阅中";
                                boolean canRenew = record.getRenewCount() == null || record.getRenewCount() < 2;
                                actionHtml = "<button class='action-btn btn-return' onclick='returnBook(" + record.getId() + ")'>归还</button>" +
                                           (canRenew ? "<button class='action-btn btn-renew' onclick='renewBook(" + record.getId() + ")'>续借</button>" : "");
                            } else if ("overdue".equals(record.getStatus())) {
                                statusClass = "status-overdue";
                                statusText = "已逾期";
                            }
                        %>
                        <tr>
                            <td><%= record.getBookTitle() != null ? record.getBookTitle() : "未知图书" %></td>
                            <td><%= record.getBorrowTime() != null ? sdf.format(record.getBorrowTime()) : "-" %></td>
                            <td><%= record.getExpectedReturnTime() != null ? sdf.format(record.getExpectedReturnTime()) : "-" %></td>
                            <td><%= record.getReturnTime() != null ? sdf.format(record.getReturnTime()) : "-" %></td>
                            <td><%= record.getRenewCount() != null ? record.getRenewCount() : 0 %></td>
                            <td><span class="status-tag <%= statusClass %>"><%= statusText %></span></td>
                            <td><%= actionHtml %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } else { %>
                <div class="empty-tip">暂无借阅记录。<a href="<%= request.getContextPath() %>/book/list" style="color:#667eea;">去浏览图书</a></div>
            <% } %>
        </div>
    </div>

    <script>
        function returnBook(recordId) {
            if (confirm("确认归还这本书吗？")) {
                var form = document.createElement('form');
                form.method = 'POST';
                form.action = '<%= request.getContextPath() %>/reader/return';
                var input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'recordId';
                input.value = recordId;
                form.appendChild(input);
                document.body.appendChild(form);
                form.submit();
            }
        }
        function renewBook(recordId) {
            if (confirm("确认续借这本书吗？续借后借阅时间将延长30天。")) {
                var form = document.createElement('form');
                form.method = 'POST';
                form.action = '<%= request.getContextPath() %>/reader/renew';
                var input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'recordId';
                input.value = recordId;
                form.appendChild(input);
                document.body.appendChild(form);
                form.submit();
            }
        }
    </script>
</body>
</html>




