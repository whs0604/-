<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>图书馆管理系统 - 登录</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: url('${pageContext.request.contextPath}/images/背景.jpg') no-repeat center center fixed;
            background-size: cover;
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }
        .login-container {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.2);
            width: 420px;
        }
        .login-header {
            text-align: center;
            margin-bottom: 30px;
        }
        .login-header h1 {
            color: #333;
            font-size: 28px;
            margin-bottom: 10px;
        }
        .login-header p {
            color: #666;
            font-size: 14px;
        }
        .login-type {
            display: flex;
            gap: 10px;
            margin-bottom: 25px;
        }
        .login-type label {
            flex: 1;
            padding: 12px;
            border: 2px solid #e0e0e0;
            border-radius: 6px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
            font-size: 14px;
        }
        .login-type input:checked + label {
            border-color: #667eea;
            background: #f0f3ff;
            color: #667eea;
            font-weight: 600;
        }
        .login-type input {
            display: none;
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
        .login-btn {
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
        .login-btn:hover {
            transform: translateY(-2px);
        }
        .error-message {
            background: #fee;
            color: #c33;
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 20px;
            text-align: center;
        }
        .hint {
            text-align: center;
            margin-top: 20px;
            color: #888;
            font-size: 13px;
            line-height: 1.8;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="login-header">
            <h1>📚 图书馆管理系统</h1>
            <p>请登录以继续</p>
        </div>
        <% if (request.getAttribute("error") != null) { %>
            <div class="error-message">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="login-type">
                <input type="radio" id="admin" name="type" value="admin" checked>
                <label for="admin">👨‍💼 管理员</label>
                <input type="radio" id="reader" name="type" value="reader">
                <label for="reader">👤 读者</label>
            </div>
            <div class="form-group">
                <label id="usernameLabel">用户名</label>
                <input type="text" id="usernameInput" name="username" placeholder="请输入用户名" required>
            </div>
            <div class="form-group">
                <label>密码</label>
                <input type="password" name="password" placeholder="请输入密码" required>
            </div>
            <button type="submit" class="login-btn">登 录</button>
        </form>
        <div class="hint">
                还没有账号？<a href="${pageContext.request.contextPath}/register" style="color: #667eea; text-decoration: none;">立即注册</a>
            </div>
    </div>
    <script>
        const typeInputs = document.querySelectorAll('input[name="type"]');
        const usernameLabel = document.getElementById('usernameLabel');
        const usernameInput = document.getElementById('usernameInput');
        
        typeInputs.forEach(input => {
            input.addEventListener('change', function() {
                if (this.value === 'reader') {
                    usernameLabel.textContent = '读者编号';
                    usernameInput.placeholder = '请输入读者编号';
                } else {
                    usernameLabel.textContent = '用户名';
                    usernameInput.placeholder = '请输入用户名';
                }
            });
        });
    </script>
</body>
</html>

