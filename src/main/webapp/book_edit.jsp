<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Book" %>
<html>
<head>
    <title>修改图书 - 图书馆管理系统</title>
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
        .header .user-info span {
            font-size: 14px;
        }
        .header .nav-btn {
            color: white;
            text-decoration: none;
            padding: 8px 16px;
            border-radius: 6px;
            background: rgba(255, 255, 255, 0.15);
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s ease;
            border: none;
            cursor: pointer;
        }
        .header .nav-btn:hover {
            background: rgba(255, 255, 255, 0.25);
            transform: translateY(-1px);
        }
        .header .nav-btn.active {
            background: rgba(255, 255, 255, 0.3);
        }
        .container {
            max-width: 600px;
            margin: 30px auto;
            padding: 0 20px;
        }
        .form-container {
            background: white;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.1);
        }
        .form-container h2 {
            margin-bottom: 30px;
            color: #333;
            font-size: 22px;
            text-align: center;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #333;
            font-weight: 500;
            font-size: 14px;
        }
        .form-group input,
        .form-group select {
            width: 100%;
            padding: 12px 15px;
            border: 1px solid #ddd;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.3s;
            box-sizing: border-box;
        }
        .form-group input:focus,
        .form-group select:focus {
            outline: none;
            border-color: #667eea;
        }
        .form-actions {
            display: flex;
            gap: 15px;
            margin-top: 30px;
        }
        .btn {
            flex: 1;
            padding: 14px;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            transition: all 0.3s;
            border: none;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        .btn-secondary {
            background: #f0f0f0;
            color: #666;
        }
        .btn-secondary:hover {
            background: #e0e0e0;
        }
        .error {
            background: #fee2e2;
            color: #dc2626;
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            font-size: 14px;
            text-align: center;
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
        Book book = (Book) request.getAttribute("book");
        if (book == null) {
            response.sendRedirect(request.getContextPath() + "/book/list?error=图书不存在");
            return;
        }
    %>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <a href="${pageContext.request.contextPath}/book/list"  >图书管理</a>
            <a href="${pageContext.request.contextPath}/admin/manage"  >管理员管理</a>
            <a href="${pageContext.request.contextPath}/reader/manage"  >读者管理</a>
            <a href="${pageContext.request.contextPath}/borrow/records"  >借阅记录</a>
            <a href="${pageContext.request.contextPath}/admin/reservation"  >预约管理</a>
            <a href="${pageContext.request.contextPath}/admin/ai" class="nav-ai" >🤖 AI助手</a>
            <span class="user-info">欢迎，<%= admin.getRealName() %></span>
            <a href="${pageContext.request.contextPath}/logout" class="nav-logout">退出登录</a>
        </div>
    </div>
    <div class="container">
        <div class="form-container">
            <h2>修改图书</h2>
            <% if (request.getAttribute("error") != null) { %>
                <div class="error"><%= request.getAttribute("error") %></div>
            <% } %>
            <form action="${pageContext.request.contextPath}/book/manage?action=edit" method="post">
                <input type="hidden" name="id" value="<%= book.getId() %>">
                <div class="form-group">
                    <label>ISBN *</label>
                    <input type="text" name="isbn" value="<%= book.getIsbn() %>" placeholder="请输入ISBN" required>
                </div>
                <div class="form-group">
                    <label>书名 *</label>
                    <input type="text" name="title" value="<%= book.getTitle() %>" placeholder="请输入书名" required>
                </div>
                <div class="form-group">
                    <label>作者 *</label>
                    <input type="text" name="author" value="<%= book.getAuthor() %>" placeholder="请输入作者" required>
                </div>
                <div class="form-group">
                    <label>出版社 *</label>
                    <input type="text" name="publisher" value="<%= book.getPublisher() %>" placeholder="请输入出版社" required>
                </div>
                <div class="form-group">
                    <label>出版日期</label>
                    <input type="date" name="publishDate" value="<%= book.getPublishDate() != null ? book.getPublishDate().toString() : "" %>">
                </div>
                <div class="form-group">
                    <label>价格 *</label>
                    <input type="number" name="price" step="0.01" value="<%= book.getPrice() %>" placeholder="请输入价格" required>
                </div>
                <div class="form-group">
                    <label>库存 *</label>
                    <input type="number" name="stock" min="0" value="<%= book.getStock() %>" placeholder="请输入库存数量" required>
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select name="status">
                        <option value="available" <%= "available".equals(book.getStatus()) ? "selected" : "" %>>可借阅</option>
                        <option value="unavailable" <%= "unavailable".equals(book.getStatus()) ? "selected" : "" %>>不可借阅</option>
                    </select>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">修改</button>
                    <a href="${pageContext.request.contextPath}/book/list" class="btn btn-secondary">取消</a>
                </div>
            </form>
        </div>
    </div>
</body>
</html>





