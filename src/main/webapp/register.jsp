<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>注册 - 图书馆管理系统</title>
    <style>
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: url('${pageContext.request.contextPath}/images/背景.jpg') no-repeat center center fixed;
            background-size: cover;
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            margin: 0;
            padding: 20px;
        }
        .container {
            background: white;
            border-radius: 12px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            padding: 40px;
            width: 100%;
            max-width: 500px;
        }
        .header {
            text-align: center;
            margin-bottom: 30px;
        }
        .header h1 {
            color: #333;
            margin: 0;
            font-size: 24px;
        }
        .header p {
            color: #666;
            margin-top: 8px;
            font-size: 14px;
        }
        .tabs {
            display: flex;
            margin-bottom: 25px;
            border-bottom: 2px solid #eee;
        }
        .tab {
            flex: 1;
            text-align: center;
            padding: 12px;
            cursor: pointer;
            font-weight: 500;
            color: #666;
            transition: all 0.3s;
            border-bottom: 3px solid transparent;
        }
        .tab.active {
            color: #667eea;
            border-bottom-color: #667eea;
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
            padding: 12px 15px;
            border: 1px solid #ddd;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.3s;
            box-sizing: border-box;
        }
        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }
        .form-group select {
            width: 100%;
            padding: 12px 15px;
            border: 1px solid #ddd;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.3s;
            box-sizing: border-box;
        }
        .form-group select:focus {
            outline: none;
            border-color: #667eea;
        }
        .btn {
            width: 100%;
            padding: 14px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            transition: transform 0.2s, box-shadow 0.2s;
        }
        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        .error {
            background: #fee2e2;
            color: #dc2626;
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 15px;
            font-size: 14px;
            text-align: center;
        }
        .success {
            background: #dcfce7;
            color: #16a34a;
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 15px;
            font-size: 14px;
            text-align: center;
        }
        .login-link {
            text-align: center;
            margin-top: 20px;
            color: #666;
            font-size: 14px;
        }
        .login-link a {
            color: #667eea;
            text-decoration: none;
        }
        .login-link a:hover {
            text-decoration: underline;
        }
        .gender-options {
            display: flex;
            gap: 20px;
        }
        .gender-option {
            display: flex;
            align-items: center;
            gap: 8px;
            cursor: pointer;
        }
        .gender-option input {
            width: auto !important;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>注册账号</h1>
            <p>请选择注册类型并填写信息</p>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="error"><%= request.getAttribute("error") %></div>
        <% } %>
        <% if (request.getAttribute("success") != null) { %>
            <div class="success"><%= request.getAttribute("success") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/register" method="post">
            <div class="tabs">
                <div class="tab <%= "admin".equals(request.getAttribute("type")) || request.getAttribute("type") == null ? "active" : "" %>" onclick="switchTab('admin')">管理员注册</div>
                <div class="tab <%= "reader".equals(request.getAttribute("type")) ? "active" : "" %>" onclick="switchTab('reader')">读者注册</div>
            </div>

            <input type="hidden" name="type" id="registerType" value="<%= request.getAttribute("type") != null ? request.getAttribute("type") : "admin" %>">

            <div id="adminForm">
                <div class="form-group">
                    <label>用户名</label>
                    <input type="text" name="username" placeholder="请输入用户名" value="<%= "admin".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("username") : "" %>">
                </div>
                <div class="form-group">
                    <label>密码</label>
                    <input type="password" name="password" placeholder="请输入密码">
                </div>
                <div class="form-group">
                    <label>确认密码</label>
                    <input type="password" name="confirmPassword" placeholder="请再次输入密码">
                </div>
                <div class="form-group">
                    <label>真实姓名</label>
                    <input type="text" name="realName" placeholder="请输入真实姓名" value="<%= "admin".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("realName") : "" %>">
                </div>
            </div>

            <div id="readerForm" style="display: none;">
                <div class="form-group">
                    <label>读者编号</label>
                    <input type="text" name="readerNo" placeholder="请输入读者编号" value="<%= "reader".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("readerNo") : "" %>">
                </div>
                <div class="form-group">
                    <label>密码</label>
                    <input type="password" name="password" placeholder="请输入密码">
                </div>
                <div class="form-group">
                    <label>确认密码</label>
                    <input type="password" name="confirmPassword" placeholder="请再次输入密码">
                </div>
                <div class="form-group">
                    <label>姓名</label>
                    <input type="text" name="name" placeholder="请输入姓名" value="<%= "reader".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("name") : "" %>">
                </div>
                <div class="form-group">
                    <label>性别</label>
                    <div class="gender-options">
                        <label class="gender-option">
                            <input type="radio" name="gender" value="male" <%= "reader".equals(request.getAttribute("type")) && "male".equals(request.getParameter("gender")) ? "checked" : "" %>> 男
                        </label>
                        <label class="gender-option">
                            <input type="radio" name="gender" value="female" <%= "reader".equals(request.getAttribute("type")) && "female".equals(request.getParameter("gender")) ? "checked" : "" %>> 女
                        </label>
                        <label class="gender-option">
                            <input type="radio" name="gender" value="other" <%= "reader".equals(request.getAttribute("type")) && (!"male".equals(request.getParameter("gender")) && !"female".equals(request.getParameter("gender"))) ? "checked" : "" %>> 其他
                        </label>
                    </div>
                </div>
                <div class="form-group">
                    <label>联系电话</label>
                    <input type="text" name="phone" placeholder="请输入联系电话" value="<%= "reader".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("phone") : "" %>">
                </div>
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" name="email" placeholder="请输入邮箱地址" value="<%= "reader".equals(request.getAttribute("type")) && request.getAttribute("error") != null ? request.getParameter("email") : "" %>">
                </div>
            </div>

            <button type="submit" class="btn">注册</button>
        </form>

        <div class="login-link">
            已有账号？<a href="${pageContext.request.contextPath}/login">立即登录</a>
        </div>
    </div>

    <script>
        function switchTab(type) {
            document.getElementById('registerType').value = type;
            
            var adminForm = document.getElementById('adminForm');
            var readerForm = document.getElementById('readerForm');
            var tabs = document.getElementsByClassName('tab');
            
            if (type === 'admin') {
                adminForm.style.display = 'block';
                readerForm.style.display = 'none';
            } else {
                adminForm.style.display = 'none';
                readerForm.style.display = 'block';
            }
            
            for (var i = 0; i < tabs.length; i++) {
                tabs[i].classList.remove('active');
            }
            event.target.classList.add('active');
        }

        document.addEventListener('DOMContentLoaded', function() {
            var type = document.getElementById('registerType').value;
            if (type === 'reader') {
                document.getElementById('adminForm').style.display = 'none';
                document.getElementById('readerForm').style.display = 'block';
            }
        });
    </script>
</body>
</html>
