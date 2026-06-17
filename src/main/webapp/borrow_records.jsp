<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.BorrowRecord" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>借阅记录 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: #f5f7fa;
            padding-top: 65px;
        }
        .header {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            z-index: 1000;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 12px 40px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 15px rgba(0,0,0,0.1);
        }
        .header h1 {
            font-size: 22px;
        }
        .header .user-info {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .header .nav-link {
            color: white;
            text-decoration: none;
            padding: 8px 16px;
            border-radius: 6px;
            background: rgba(255, 255, 255, 0.15);
        }
        .header .nav-link:hover {
            background: rgba(255, 255, 255, 0.2);
        }
        .header .logout-btn {
            background: rgba(255,255,255,0.2);
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            font-size: 14px;
        }
        .container {
            max-width: 1400px;
            margin: 30px auto;
            padding: 0 20px;
        }
        .page-title {
            margin-bottom: 20px;
            color: #333;
        }
        .alert-success {
            background: #d4edda;
            color: #155724;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        .alert-error {
            background: #f8d7da;
            color: #721c24;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        .records-table {
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        .records-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .records-table th {
            background: #f8f9fa;
            padding: 15px;
            text-align: left;
            font-weight: 600;
            color: #333;
            border-bottom: 2px solid #eee;
        }
        .records-table td {
            padding: 15px;
            border-bottom: 1px solid #eee;
            color: #666;
        }
        .records-table tr:hover {
            background: #f8f9fa;
        }
        .status-borrowed {
            background: #fff3cd;
            color: #856404;
            padding: 5px 12px;
            border-radius: 20px;
            font-size: 12px;
        }
        .status-returned {
            background: #d4edda;
            color: #155724;
            padding: 5px 12px;
            border-radius: 20px;
            font-size: 12px;
        }
        .status-overdue {
            background: #f8d7da;
            color: #721c24;
            padding: 5px 12px;
            border-radius: 20px;
            font-size: 12px;
        }
        .return-btn {
            background: #e74c3c;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
        }
        .return-btn:hover {
            background: #c0392b;
        }
        .btn-disabled {
            background: #ccc;
            cursor: not-allowed;
            color: #999;
        }
    </style>
</head>
<body>
    <%
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
    %>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <a href="${pageContext.request.contextPath}/book/list">图书管理</a>
            <a href="${pageContext.request.contextPath}/admin/manage">管理员管理</a>
            <a href="${pageContext.request.contextPath}/reader/manage">读者管理</a>
            <a href="${pageContext.request.contextPath}/borrow/records" class="active">借阅记录</a>
            <a href="${pageContext.request.contextPath}/admin/reservation">预约管理</a>
            <a href="${pageContext.request.contextPath}/admin/ai" class="nav-ai">🤖 AI助手</a>
            <span class="user-info">欢迎，<%= admin.getRealName() %></span>
            <a href="${pageContext.request.contextPath}/logout" class="nav-logout">退出登录</a>
        </div>
    </div>
    <div class="container">
        <h2 class="page-title">借阅记录</h2>
        
        <% if (request.getAttribute("success") != null) { %>
            <div class="alert-success"><%= request.getAttribute("success") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert-error"><%= request.getAttribute("error") %></div>
        <% } %>
        
        <div class="records-table">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>读者编号</th>
                        <th>读者姓名</th>
                        <th>图书名称</th>
                        <th>借阅时间</th>
                        <th>归还时间</th>
                        <th>状态</th>
                        <th>操作人</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        List<BorrowRecord> records = (List<BorrowRecord>) request.getAttribute("records");
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        if (records != null && !records.isEmpty()) {
                            for (BorrowRecord record : records) {
                    %>
                    <tr>
                        <td><%= record.getId() %></td>
                        <td><%= record.getReaderNo() != null ? record.getReaderNo() : "-" %></td>
                        <td><%= record.getReaderName() != null ? record.getReaderName() : "-" %></td>
                        <td><%= record.getBookTitle() != null ? record.getBookTitle() : "-" %></td>
                        <td><%= record.getBorrowTime() != null ? sdf.format(record.getBorrowTime()) : "-" %></td>
                        <td><%= record.getReturnTime() != null ? sdf.format(record.getReturnTime()) : "-" %></td>
                        <td>
                            <%
                                String statusClass = "";
                                String statusText = "";
                                if ("borrowed".equals(record.getStatus())) {
                                    statusClass = "status-borrowed";
                                    statusText = "借阅中";
                                } else if ("returned".equals(record.getStatus())) {
                                    statusClass = "status-returned";
                                    statusText = "已归还";
                                } else if ("overdue".equals(record.getStatus())) {
                                    statusClass = "status-overdue";
                                    statusText = "已逾期";
                                }
                            %>
                            <span class="<%= statusClass %>"><%= statusText %></span>
                        </td>
                        <td><%= record.getAdminName() != null ? record.getAdminName() : "-" %></td>
                        <td>
                            <% if ("borrowed".equals(record.getStatus())) { %>
                                <form action="${pageContext.request.contextPath}/borrow/return" method="post" style="display: inline;">
                                    <input type="hidden" name="recordId" value="<%= record.getId() %>">
                                    <button type="submit" class="return-btn" onclick="return confirm('确定要归还该图书吗？')">归还</button>
                                </form>
                            <% } else { %>
                                <span class="btn-disabled">已归还</span>
                            <% } %>
                        </td>
                    </tr>
                    <%
                            }
                        } else {
                    %>
                    <tr>
                        <td colspan="9" style="text-align: center; padding: 40px; color: #999;">
                            暂无借阅记录
                        </td>
                    </tr>
                    <%
                        }
                    %>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>



