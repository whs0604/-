<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Book" %>
<%@ page import="com.example.bean.Admin" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>上传封面 - 图书馆管理系统</title>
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
        .header .nav-link {
            color: white;
            text-decoration: none;
            padding: 8px 20px;
            border-radius: 5px;
            background: rgba(255, 255, 255, 0.1);
        }
        .container {
            max-width: 600px;
            margin: 30px auto;
            padding: 0 20px;
        }
        .upload-box {
            background: white;
            border-radius: 15px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
            padding: 30px;
        }
        .upload-box h2 {
            margin-bottom: 20px;
            color: #333;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 600;
            color: #666;
        }
        .form-group input[type="file"] {
            width: 100%;
            padding: 10px;
            border: 2px dashed #ddd;
            border-radius: 8px;
            cursor: pointer;
            background: #f8f9fa;
        }
        .form-group input[type="file"]:hover {
            border-color: #667eea;
            background: #f0f1ff;
        }
        .btn {
            padding: 12px 30px;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        .btn-secondary {
            background: #6c757d;
            color: white;
            margin-left: 10px;
        }
        .message {
            padding: 12px 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        .success {
            background: #d4edda;
            color: #155724;
        }
        .error {
            background: #f8d7da;
            color: #721c24;
        }
        .current-cover {
            margin-bottom: 20px;
            padding: 15px;
            border: 1px solid #eee;
            border-radius: 8px;
        }
        .current-cover img {
            max-width: 150px;
            height: auto;
            border-radius: 5px;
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
            response.sendRedirect(request.getContextPath() + "/book/list");
            return;
        }
    %>
    <div class="header">
        <h1>📚 图书馆管理系统</h1>
        <a href="${pageContext.request.contextPath}/book/list" class="nav-link">返回列表</a>
    </div>
    <div class="container">
        <div class="upload-box">
            <h2>上传图书封面 - <%= book.getTitle() %></h2>
            
            <% if (request.getAttribute("success") != null) { %>
                <div class="message success"><%= request.getAttribute("success") %></div>
            <% } %>
            <% if (request.getAttribute("error") != null) { %>
                <div class="message error"><%= request.getAttribute("error") %></div>
            <% } %>
            
            <div class="current-cover">
                <label>当前封面：</label>
                <% 
                String uploadCoverUrl = book.getCoverUrl();
                if (uploadCoverUrl != null && !uploadCoverUrl.trim().isEmpty()) {
                    if (!uploadCoverUrl.startsWith("http") && !uploadCoverUrl.startsWith("/")) {
                        uploadCoverUrl = request.getContextPath() + "/" + uploadCoverUrl;
                    }
                %>
                    <img src="<%= uploadCoverUrl %>" alt="当前封面" style="max-width:150px;">
                <% } else { %>
                    <span style="color: #999;">暂无封面</span>
                <% } %>
            </div>
            
            <form action="${pageContext.request.contextPath}/book/upload" method="post" enctype="multipart/form-data">
                <input type="hidden" name="bookId" value="<%= book.getId() %>">
                
                <div class="form-group">
                    <label>选择新封面图片：</label>
                    <input type="file" name="coverImage" accept="image/*">
                </div>
                
                <button type="submit" class="btn btn-primary">上传封面</button>
                <a href="${pageContext.request.contextPath}/book/detail?id=<%= book.getId() %>" class="btn btn-secondary">取消</a>
            </form>
        </div>
    </div>
</body>
</html>
