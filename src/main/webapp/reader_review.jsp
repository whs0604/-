<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.bean.BookReview" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    List<BookReview> reviews = (List<BookReview>) request.getAttribute("reviews");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的评论 - 图书馆管理系统</title>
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
        .card h2 { color: #333; margin-bottom: 20px; font-size: 20px; }
        .review-item { padding: 20px; border-bottom: 1px solid #eee; }
        .review-item:last-child { border-bottom: none; }
        .review-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
        .review-book { font-size: 16px; font-weight: 600; color: #333; }
        .review-date { font-size: 12px; color: #999; }
        .stars { color: #f39c12; font-size: 16px; margin-bottom: 8px; }
        .review-content { color: #555; line-height: 1.7; margin-bottom: 10px; }
        .btn-delete { background: #e74c3c; color: white; border: none; padding: 5px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .empty-tip { text-align: center; color: #888; padding: 50px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📝 我的评论</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" class="active">我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="card">
            <h2>⭐ 评论列表 (<%= reviews != null ? reviews.size() : 0 %>)</h2>
            <% if (reviews != null && !reviews.isEmpty()) { %>
                <% for (BookReview r : reviews) { %>
                    <div class="review-item">
                        <div class="review-header">
                            <span class="review-book"><%= r.getBookTitle() != null ? r.getBookTitle() : "未知图书" %></span>
                            <span class="review-date"><%= r.getCreateTime() != null ? sdf.format(r.getCreateTime()) : "" %></span>
                        </div>
                        <div class="stars">
                            <% int rating = r.getRating() != null ? r.getRating() : 5;
                               for (int i = 1; i <= 5; i++) { if (i <= rating) out.print("★"); else out.print("☆"); }
                            %>
                            <span style="color:#999;font-size:12px;margin-left:8px;"><%= rating %> 分</span>
                        </div>
                        <div class="review-content"><%= r.getComment() != null ? r.getComment() : "" %></div>
                        <button class="btn-delete" onclick="deleteReview(<%= r.getId() %>)">删除评论</button>
                    </div>
                <% } %>
            <% } else { %>
                <div class="empty-tip">暂无评论</div>
            <% } %>
        </div>
    </div>

    <script>
        function deleteReview(id) {
            if (confirm("确认删除这条评论吗？")) {
                var form = document.createElement('form');
                form.method = 'POST'; form.action = '<%= request.getContextPath() %>/reader/review';
                var in1 = document.createElement('input'); in1.type='hidden'; in1.name='action'; in1.value='delete';
                var in2 = document.createElement('input'); in2.type='hidden'; in2.name='id'; in2.value=id;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form); form.submit();
            }
        }
    </script>
</body>
</html>




