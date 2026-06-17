<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    Reader r = (Reader) request.getAttribute("reader");
    if (r == null) r = reader;
    String success = (String) request.getAttribute("success");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>个人资料 - 图书馆管理系统</title>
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
        .container { max-width: 900px; margin: 20px auto; padding: 0 20px; }
        .card { background: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.08); margin-bottom: 20px; }
        .card h2 { color: #333; margin-bottom: 20px; font-size: 18px; padding-bottom: 10px; border-bottom: 2px solid #667eea; }
        .form-group { margin-bottom: 18px; }
        .form-group label { display: block; color: #555; font-size: 14px; margin-bottom: 6px; font-weight: 500; }
        .form-group input { width: 100%; padding: 10px 14px; border: 1px solid #ddd; border-radius: 6px; font-size: 14px; transition: border-color 0.3s; }
        .form-group input:focus { outline: none; border-color: #667eea; }
        .form-group input[readonly] { background: #f5f5f5; color: #666; }
        .btn-primary { background: #667eea; color: white; border: none; padding: 10px 25px; border-radius: 6px; cursor: pointer; font-size: 14px; font-weight: 500; }
        .btn-primary:hover { opacity: 0.9; }
        .success { background: #d4edda; color: #155724; padding: 12px 18px; border-radius: 6px; margin-bottom: 15px; border: 1px solid #c3e6cb; }
        .error { background: #f8d7da; color: #721c24; padding: 12px 18px; border-radius: 6px; margin-bottom: 15px; border: 1px solid #f5c6cb; }
        .info-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>👤 个人资料</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/profile" class="active">个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="card">
            <h2>基本信息</h2>
            <% if (success != null) { %><div class="success"><%= success %></div><% } %>
            <% if (error != null) { %><div class="error"><%= error %></div><% } %>
            <form method="post" action="<%= request.getContextPath() %>/reader/profile">
                <input type="hidden" name="action" value="update">
                <div class="info-row">
                    <div class="form-group">
                        <label>读者编号</label>
                        <input type="text" value="<%= r.getReaderNo() %>" readonly>
                    </div>
                    <div class="form-group">
                        <label>姓名</label>
                        <input type="text" name="name" value="<%= r.getName() %>">
                    </div>
                    <div class="form-group">
                        <label>性别</label>
                        <input type="text" name="gender" value="<%= r.getGender() != null ? r.getGender() : "" %>">
                    </div>
                    <div class="form-group">
                        <label>电话</label>
                        <input type="text" name="phone" value="<%= r.getPhone() != null ? r.getPhone() : "" %>">
                    </div>
                    <div class="form-group">
                        <label>邮箱</label>
                        <input type="text" name="email" value="<%= r.getEmail() != null ? r.getEmail() : "" %>">
                    </div>
                    <div class="form-group">
                        <label>账户状态</label>
                        <input type="text" value="<%= "active".equals(r.getStatus()) ? "正常" : "禁用" %>" readonly>
                    </div>
                </div>
                <button type="submit" class="btn-primary">保存修改</button>
            </form>
        </div>

        <div class="card">
            <h2>修改密码</h2>
            <form method="post" action="<%= request.getContextPath() %>/reader/profile">
                <input type="hidden" name="action" value="password">
                <div class="form-group">
                    <label>原密码</label>
                    <input type="password" name="oldPassword" placeholder="请输入当前密码">
                </div>
                <div class="form-group">
                    <label>新密码</label>
                    <input type="password" name="newPassword" placeholder="请输入新密码（至少4位）">
                </div>
                <div class="form-group">
                    <label>确认新密码</label>
                    <input type="password" name="confirmPassword" placeholder="请再次输入新密码">
                </div>
                <button type="submit" class="btn-primary">修改密码</button>
            </form>
        </div>
    </div>
</body>
</html>




