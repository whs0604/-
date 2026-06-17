<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Book" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%
    List<String> categories = (List<String>) request.getAttribute("categories");
    if (categories == null) categories = new ArrayList<>();
    String currentCategory = (String) request.getAttribute("category");
    Admin admin = (Admin) session.getAttribute("admin");
    Reader reader = (Reader) session.getAttribute("reader");
    boolean isAdmin = (admin != null);
    boolean readerCheck = (reader != null);
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>图书列表 - 图书馆管理系统</title>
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
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            border: none;
            cursor: pointer;
            position: relative;
        }
        .header .nav-btn:hover {
            background: rgba(255, 255, 255, 0.25);
            transform: translateY(-1px);
        }
        .header .nav-btn.active {
            background: rgba(255, 255, 255, 0.3);
        }
        .container {
            max-width: 1200px;
            margin: 30px auto;
            padding: 0 20px;
        }
        .search-bar {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            margin-bottom: 20px;
            display: flex;
            gap: 10px;
        }
        .search-bar input {
            flex: 1;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .search-bar button {
            padding: 12px 30px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
        }
        .search-bar .add-btn {
            padding: 12px 20px;
            background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            white-space: nowrap;
        }
        .search-bar .add-btn:hover {
            background: linear-gradient(135deg, #219a52 0%, #27ae60 100%);
        }
        .search-bar select {
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
            min-width: 150px;
            background: white;
            cursor: pointer;
        }
        .search-bar select:focus {
            border-color: #667eea;
            outline: none;
        }
        .book-table {
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        .book-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .book-table th {
            background: #f8f9fa;
            padding: 15px;
            text-align: left;
            font-weight: 600;
            color: #333;
            border-bottom: 2px solid #eee;
        }
        .book-table td {
            padding: 15px;
            border-bottom: 1px solid #eee;
            color: #666;
        }
        .book-table tr:hover {
            background: #f8f9fa;
        }
        .stock-warning {
            color: #e74c3c;
            font-weight: 600;
        }
        .stock-normal {
            color: #27ae60;
            font-weight: 600;
        }
        .status-available {
            color: #27ae60;
            font-weight: 600;
        }
        .status-unavailable {
            color: #e74c3c;
            font-weight: 600;
        }
        .borrow-btn {
            background: #27ae60;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            display: inline-block;
            margin-left: 5px;
        }
        .borrow-btn:hover {
            background: #219a52;
        }
        .borrow-btn:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        .detail-btn {
            background: #3498db;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            display: inline-block;
            vertical-align: middle;
            margin-right: 5px;
        }
        .detail-btn:hover {
            background: #2980b9;
        }
        .edit-btn {
            background: #f39c12;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            display: inline-block;
            vertical-align: middle;
            margin-right: 5px;
        }
        .edit-btn:hover {
            background: #e67e22;
        }
        .delete-btn {
            background: #e74c3c;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            display: inline-block;
            vertical-align: middle;
            margin-right: 5px;
        }
        .delete-btn:hover {
            background: #c0392b;
        }
        .borrow-btn.disabled {
            background: #ccc;
            cursor: not-allowed;
            pointer-events: none;
        }
        .pagination {
            display: flex;
            justify-content: center;
            gap: 10px;
            padding: 20px;
            background: white;
            border-radius: 0 0 10px 10px;
        }
        .pagination a, .pagination span {
            padding: 8px 16px;
            border: 1px solid #ddd;
            border-radius: 5px;
            text-decoration: none;
            color: #333;
        }
        .pagination a:hover {
            background: #667eea;
            color: white;
            border-color: #667eea;
        }
        .pagination .active {
            background: #667eea;
            color: white;
            border-color: #667eea;
        }
        .page-info {
            text-align: center;
            padding: 15px;
            color: #666;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <%
        if (!isAdmin && !readerCheck) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
    %>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <% if (isAdmin) { %>
                <a href="${pageContext.request.contextPath}/book/list" class="active">图书管理</a>
                <a href="${pageContext.request.contextPath}/admin/manage">管理员管理</a>
                <a href="${pageContext.request.contextPath}/reader/manage">读者管理</a>
                <a href="${pageContext.request.contextPath}/borrow/records">借阅记录</a>
                <a href="${pageContext.request.contextPath}/admin/reservation">预约管理</a>
                <a href="${pageContext.request.contextPath}/admin/ai" class="nav-ai">AI助手</a>
                <span class="user-info">欢迎，<%= admin.getRealName() %></span>
                <a href="${pageContext.request.contextPath}/logout" class="nav-logout">退出登录</a>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/reader/home">读者中心</a>
                <a href="${pageContext.request.contextPath}/book/list" class="active">图书列表</a>
                <a href="${pageContext.request.contextPath}/reader/favorite">我的收藏</a>
                <a href="${pageContext.request.contextPath}/reader/reservation">预约管理</a>
                <a href="${pageContext.request.contextPath}/reader/review">我的评论</a>
                <a href="${pageContext.request.contextPath}/reader/ai" class="nav-ai">🤖 AI助手</a>
                <a href="${pageContext.request.contextPath}/reader/profile">个人资料</a>
                <span class="user-info">欢迎，<%= reader.getName() %></span>
                <a href="${pageContext.request.contextPath}/logout" class="nav-logout">退出登录</a>
            <% } %>
        </div>
    </div>
    <div class="container">
        <div class="search-bar">
            <form action="${pageContext.request.contextPath}/book/list" method="get" accept-charset="UTF-8" style="display: flex; gap: 10px; width: 100%; flex-wrap: wrap;">
                <select name="category" onchange="this.form.submit()">
                    <option value="">全部分类</option>
                    <% for (String cat : categories) { %>
                        <option value="<%= cat %>" <%= cat.equals(currentCategory) ? "selected" : "" %>><%= cat %></option>
                    <% } %>
                </select>
                <input type="text" name="keyword" placeholder="请输入书名或作者进行搜索..." value="${keyword != null ? keyword : ''}">
                <button type="submit">搜索</button>
                <% if (currentCategory != null && !currentCategory.isEmpty()) { %>
                    <a href="${pageContext.request.contextPath}/book/list" style="padding: 12px 20px; background: #95a5a6; color: white; border-radius: 5px; text-decoration: none; font-size: 14px;">清除筛选</a>
                <% } %>
            </form>
            <% if (isAdmin) { %>
                <a href="${pageContext.request.contextPath}/book/manage?action=add" class="add-btn">添加图书</a>
            <% } %>
        </div>
        <div class="book-table">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>ISBN</th>
                        <th>书名</th>
                        <th>作者</th>
                        <th>分类</th>
                        <th>出版社</th>
                        <th>价格</th>
                        <th>库存</th>
                        <th>状态</th>
                        <th>图书封面</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        List<Book> bookList = (List<Book>) request.getAttribute("bookList");
                        if (bookList != null && !bookList.isEmpty()) {
                            for (Book book : bookList) {
                    %>
                    <tr>
                        <td><%= book.getId() %></td>
                        <td><%= book.getIsbn() %></td>
                        <td><%= book.getTitle() %></td>
                        <td><%= book.getAuthor() %></td>
                        <td><%= book.getCategory() != null ? book.getCategory() : "-" %></td>
                        <td><%= book.getPublisher() != null ? book.getPublisher() : "-" %></td>
                        <td>¥<%= book.getPrice() %></td>
                        <td class="<%= book.getStock() > 0 ? "stock-normal" : "stock-warning" %>">
                            <%= book.getStock() %>
                        </td>
                        <td class="<%= "available".equals(book.getStatus()) ? "status-available" : "status-unavailable" %>">
                            <%= "available".equals(book.getStatus()) ? "可借阅" : "不可借阅" %>
                        </td>
                        <td>
                            <%
                                String coverPath = book.getCoverUrl();
                                if (coverPath != null && !coverPath.trim().isEmpty()) {
                                    if (!coverPath.startsWith("http") && !coverPath.startsWith("/")) {
                                        coverPath = request.getContextPath() + "/" + coverPath;
                                    }
                                } else {
                                    coverPath = "https://picsum.photos/seed/default/50/70";
                                }
                            %>
                            <img src="<%= coverPath %>" 
                                 alt="<%= book.getTitle() %>" 
                                 class="cover-thumb" 
                                 style="width: 50px; height: 70px; object-fit: cover; border-radius: 3px;">
                        </td>
                        <td style="white-space: nowrap;">
                            <a href="${pageContext.request.contextPath}/book/detail?id=<%= book.getId() %>" class="detail-btn">详情</a>
                            <% if (isAdmin) { %>
                                <a href="${pageContext.request.contextPath}/book/manage?action=edit&id=<%= book.getId() %>" class="edit-btn">编辑</a>
                                <a href="${pageContext.request.contextPath}/book/manage?action=delete&id=<%= book.getId() %>" class="delete-btn" onclick="return confirm('确定要删除这本图书吗？'); return false;">删除</a>
                            <% } %>
                            <% if (isAdmin) { %>
                                <% if (book.getStock() > 0 && "available".equals(book.getStatus())) { %>
                                    <a href="${pageContext.request.contextPath}/borrow?bookId=<%= book.getId() %>" class="borrow-btn">借阅</a>
                                <% } else { %>
                                    <span class="borrow-btn disabled">不可借阅</span>
                                <% } %>
                            <% } else { %>
                                <!-- 读者端：库存>0显示预约按钮，库存=0显示暂无库存 -->
                                <% if (book.getStock() > 0 && "available".equals(book.getStatus())) { %>
                                    <a href="${pageContext.request.contextPath}/reader/reservation?action=add&bookId=<%= book.getId() %>" class="borrow-btn">📅 预约</a>
                                <% } else { %>
                                    <span class="borrow-btn disabled">暂无库存</span>
                                <% } %>
                            <% } %>
                        </td>
                    </tr>
                    <%
                            }
                        } else {
                    %>
                    <tr>
                        <td colspan="10" style="text-align: center; padding: 40px; color: #999;">
                            暂无图书数据
                        </td>
                    </tr>
                    <%
                        }
                    %>
                </tbody>
            </table>
            <%
                Integer totalCount = (Integer) request.getAttribute("totalCount");
                Integer currentPage = (Integer) request.getAttribute("currentPage");
                Integer totalPages = (Integer) request.getAttribute("totalPages");
                String keyword = (String) request.getAttribute("keyword");
                String category = (String) request.getAttribute("category");
            %>
            <div class="page-info">
                共 <%= totalCount %> 条记录，第 <%= currentPage %> / <%= totalPages %> 页
            </div>
            <div class="pagination">
                <% if (currentPage > 1) { %>
                    <a href="${pageContext.request.contextPath}/book/list?page=1<%= keyword != null ? "&keyword=" + keyword : "" %><%= category != null ? "&category=" + category : "" %>">首页</a>
                    <a href="${pageContext.request.contextPath}/book/list?page=<%= currentPage - 1 %><%= keyword != null ? "&keyword=" + keyword : "" %><%= category != null ? "&category=" + category : "" %>">上一页</a>
                <% } %>

                <%
                    int startPage = Math.max(1, currentPage - 2);
                    int endPage = Math.min(totalPages, currentPage + 2);
                    for (int i = startPage; i <= endPage; i++) {
                %>
                    <% if (i == currentPage) { %>
                        <span class="active"><%= i %></span>
                    <% } else { %>
                        <a href="${pageContext.request.contextPath}/book/list?page=<%= i %><%= keyword != null ? "&keyword=" + keyword : "" %><%= category != null ? "&category=" + category : "" %>"><%= i %></a>
                    <% } %>
                <% } %>

                <% if (currentPage < totalPages) { %>
                    <a href="${pageContext.request.contextPath}/book/list?page=<%= currentPage + 1 %><%= keyword != null ? "&keyword=" + keyword : "" %><%= category != null ? "&category=" + category : "" %>">下一页</a>
                    <a href="${pageContext.request.contextPath}/book/list?page=<%= totalPages %><%= keyword != null ? "&keyword=" + keyword : "" %><%= category != null ? "&category=" + category : "" %>">末页</a>
                <% } %>
            </div>
        </div>
    </div>
</body>
</html>

