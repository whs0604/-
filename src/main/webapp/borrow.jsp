<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Book" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reader" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>图书借阅 - 图书馆管理系统</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: #f5f7fa;
        }
        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px 40px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .header h1 {
            font-size: 24px;
        }
        .header .user-info {
            display: flex;
            align-items: center;
            gap: 20px;
        }
        .header .user-info span {
            font-size: 14px;
        }
        .header .logout-btn, .header .back-btn {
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
            max-width: 800px;
            margin: 30px auto;
            padding: 0 20px;
        }
        .borrow-card {
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        .card-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px;
            text-align: center;
        }
        .card-header h2 {
            font-size: 22px;
        }
        .card-body {
            padding: 30px;
        }
        .book-info {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 30px;
        }
        .book-info h3 {
            color: #333;
            margin-bottom: 15px;
        }
        .book-info p {
            color: #666;
            margin: 8px 0;
        }
        .book-info .highlight {
            color: #667eea;
            font-weight: 600;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #333;
            font-weight: 500;
        }
        .form-group input {
            width: 100%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
            transition: border-color 0.3s;
        }
        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }
        .borrow-btn {
            width: 100%;
            padding: 12px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            transition: transform 0.2s;
        }
        .borrow-btn:hover {
            transform: translateY(-2px);
        }
        .borrow-btn:disabled {
            background: #ccc;
            cursor: not-allowed;
            transform: none;
        }
        .error-message {
            background: #fee;
            color: #c33;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
            text-align: center;
        }
        .success-message {
            background: #e8f5e9;
            color: #2e7d32;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
            text-align: center;
        }
        .tips {
            background: #fff3cd;
            padding: 15px;
            border-radius: 5px;
            margin-top: 20px;
        }
        .tips h4 {
            color: #856404;
            margin-bottom: 10px;
        }
        .tips ul {
            color: #856404;
            margin-left: 20px;
        }
        .tips li {
            margin: 5px 0;
        }
    </style>
</head>
<body>
    <%
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        boolean isAdmin = admin != null;
        boolean isReader = reader != null;
        if (!isAdmin && !isReader) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
    %>
    <div class="header">
        <h1>📚 图书馆管理系统</h1>
        <div class="user-info">
            <% if (isAdmin) { %>
                <a href="${pageContext.request.contextPath}/book/list" class="nav-btn active">图书管理</a>
                <a href="${pageContext.request.contextPath}/admin/manage" class="nav-btn">管理员管理</a>
                <a href="${pageContext.request.contextPath}/reader/manage" class="nav-btn">读者管理</a>
                <a href="${pageContext.request.contextPath}/borrow/records" class="nav-btn">借阅记录</a>
                <span>欢迎，<%= admin.getRealName() %></span>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/reader/home" class="nav-btn">读者中心</a>
                <a href="${pageContext.request.contextPath}/book/list" class="nav-btn">图书列表</a>
                <a href="${pageContext.request.contextPath}/reader/favorite" class="nav-btn">我的收藏</a>
                <a href="${pageContext.request.contextPath}/reader/ai" class="nav-btn">🤖 AI助手</a>
                <span>欢迎，<%= reader.getName() %></span>
            <% } %>
            <a href="${pageContext.request.contextPath}/book/list" class="back-btn">返回列表</a>
            <a href="${pageContext.request.contextPath}/logout" class="logout-btn">退出登录</a>
        </div>
    </div>
    <div class="container">
        <div class="borrow-card">
            <div class="card-header">
                <h2>📖 图书借阅</h2>
            </div>
            <div class="card-body">
                <% if (request.getAttribute("error") != null) { %>
                    <div class="error-message">
                        <%= request.getAttribute("error") %>
                    </div>
                <% } %>
                <% if (request.getAttribute("success") != null) { %>
                    <div class="success-message">
                        <%= request.getAttribute("success") %>
                    </div>
                <% } %>

                <%
                    Book book = (Book) request.getAttribute("book");
                    if (book != null) {
                %>
                <div class="book-info">
                    <h3>借阅图书信息</h3>
                    <p><strong>书名：</strong><span class="highlight"><%= book.getTitle() %></span></p>
                    <p><strong>作者：</strong><%= book.getAuthor() %></p>
                    <p><strong>ISBN：</strong><%= book.getIsbn() %></p>
                    <p><strong>出版社：</strong><%= book.getPublisher() != null ? book.getPublisher() : "-" %></p>
                    <p><strong>价格：</strong>¥<%= book.getPrice() %></p>
                    <p><strong>当前库存：</strong><span class="highlight"><%= book.getStock() %></span></p>
                    <p><strong>图书状态：</strong><span class="highlight"><%= "available".equals(book.getStatus()) ? "可借阅" : "不可借阅" %></span></p>
                </div>
                <form action="${pageContext.request.contextPath}/borrow" method="post">
                    <input type="hidden" name="bookId" value="<%= book.getId() %>">
                    <% if (isAdmin) { %>
                    <div class="form-group">
                        <label>读者编号</label>
                        <input type="text" name="readerNo" placeholder="请输入读者编号（如：R001）" required>
                    </div>
                    <% } else { %>
                        <div class="form-group">
                            <label>借阅人</label>
                            <input type="text" value="<%= reader.getReaderNo() %> - <%= reader.getName() %>" readonly style="background: #f5f5f5;">
                        </div>
                    <% } %>
                    <button type="submit" class="borrow-btn" <%= book.getStock() <= 0 || !"available".equals(book.getStatus()) ? "disabled" : "" %>>
                        <%= (book.getStock() > 0 && "available".equals(book.getStatus())) ? "确认借阅" : "不可借阅" %>
                    </button>
                </form>
                <% } else { %>
                <div style="text-align: center; padding: 40px; color: #999;">
                    <p>未选择图书，请从图书列表中选择要借阅的图书</p>
                    <p style="margin-top: 20px;">
                        <a href="${pageContext.request.contextPath}/book/list" style="color: #667eea; text-decoration: none;">返回图书列表</a>
                    </p>
                </div>
                <% } %>

                <div class="tips">
                    <h4>💡 借阅提示</h4>
                    <ul>
                        <li>每位读者最多可借阅5本图书</li>
                        <li>请确保输入正确的读者编号</li>
                        <li>库存不足或图书状态不可用时无法借阅</li>
                        <li>测试读者编号：R001、R002、R003、R004</li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</body>
</html>

