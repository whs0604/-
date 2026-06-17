<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.bean.Favorite" %>
<%@ page import="java.util.List" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Favorite> favorites = (List<Favorite>) request.getAttribute("favorites");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的收藏 - 图书馆管理系统</title>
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
        .book-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
        .book-item { display: flex; gap: 15px; padding: 15px; background: #f8f9ff; border-radius: 10px; transition: all 0.3s; }
        .book-item:hover { transform: translateY(-3px); box-shadow: 0 6px 20px rgba(0,0,0,0.1); }
        .book-item img { width: 80px; height: 110px; object-fit: cover; border-radius: 6px; background: #ddd; }
        .book-item-info { flex: 1; }
        .book-item-info h4 { color: #333; font-size: 15px; margin-bottom: 5px; }
        .book-item-info p { color: #888; font-size: 13px; margin-bottom: 3px; }
        .book-item-info .category { display: inline-block; background: #e0e7ff; color: #667eea; padding: 2px 10px; border-radius: 10px; font-size: 12px; margin-top: 5px; }
        .btn-borrow { background: #667eea; color: white; border: none; padding: 6px 15px; border-radius: 4px; cursor: pointer; font-size: 12px; margin-top: 10px; }
        .btn-remove { background: #e74c3c; color: white; border: none; padding: 6px 15px; border-radius: 4px; cursor: pointer; font-size: 12px; margin-top: 10px; margin-left: 5px; }
        .btn-borrow:hover, .btn-remove:hover { opacity: 0.85; }
        .empty-tip { text-align: center; color: #888; padding: 50px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📚 我的收藏</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" class="active">我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" style="background: rgba(34,197,94,0.8);" >🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="card">
            <h2>⭐ 我的收藏 (<%= favorites != null ? favorites.size() : 0 %>)</h2>
            <% if (favorites != null && !favorites.isEmpty()) { %>
                <div class="book-grid">
                <% for (Favorite fav : favorites) { %>
                    <div class="book-item">
                        <%
                            String favCover = fav.getBookCoverUrl();
                            String favCoverUrl = request.getContextPath() + "/images/default-book.jpg";
                            if (favCover != null && !favCover.trim().isEmpty()) {
                                if (favCover.startsWith("http")) {
                                    favCoverUrl = favCover;
                                } else if (favCover.startsWith("/")) {
                                    favCoverUrl = request.getContextPath() + favCover;
                                } else {
                                    favCoverUrl = request.getContextPath() + "/" + favCover;
                                }
                            }
                        %>
                        <img src="<%= favCoverUrl %>" alt="封面">
                        <div class="book-item-info">
                            <h4><%= fav.getBookTitle() != null ? fav.getBookTitle() : "未知图书" %></h4>
                            <p>作者：<%= fav.getBookAuthor() != null ? fav.getBookAuthor() : "-" %></p>
                            <span class="category"><%= fav.getBookCategory() != null ? fav.getBookCategory() : "未分类" %></span>
                            <div>
                                <button class="btn-borrow" onclick="location.href='<%= request.getContextPath() %>/book/detail?id=<%= fav.getBookId() %>'">查看详情</button>
                                <button class="btn-remove" onclick="removeFavorite(<%= fav.getBookId() %>)">取消收藏</button>
                            </div>
                        </div>
                    </div>
                <% } %>
                </div>
            <% } else { %>
                <div class="empty-tip">暂无收藏。<a href="<%= request.getContextPath() %>/book/list" style="color:#667eea;">去浏览图书</a></div>
            <% } %>
        </div>
    </div>

    <script>
        function removeFavorite(bookId) {
            if (confirm("确认取消收藏吗？")) {
                var form = document.createElement('form');
                form.method = 'POST';
                form.action = '<%= request.getContextPath() %>/reader/favorite';
                var in1 = document.createElement('input');
                in1.type = 'hidden'; in1.name = 'action'; in1.value = 'delete';
                var in2 = document.createElement('input');
                in2.type = 'hidden'; in2.name = 'bookId'; in2.value = bookId;
                form.appendChild(in1); form.appendChild(in2);
                document.body.appendChild(form);
                form.submit();
            }
        }
    </script>
</body>
</html>




