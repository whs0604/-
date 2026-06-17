<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Book" %>
<%@ page import="com.example.bean.Admin" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="com.example.dao.FavoriteDAO" %>
<%@ page import="com.example.dao.BookReviewDAO" %>
<%@ page import="com.example.bean.BookReview" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    Admin admin = (Admin) session.getAttribute("admin");
    Reader reader = (Reader) session.getAttribute("reader");
    if (admin == null && reader == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    Book book = (Book) request.getAttribute("book");
    if (book == null) {
        response.sendRedirect(request.getContextPath() + "/book/list");
        return;
    }
    boolean isReader = reader != null;

    // 收藏状态
    boolean isFavorited = false;
    if (isReader) {
        FavoriteDAO favDAO = new FavoriteDAO();
        isFavorited = favDAO.exists(reader.getId(), book.getId());
    }

    // 评分
    BookReviewDAO reviewDAO = new BookReviewDAO();
    double avgRating = reviewDAO.getAverageRating(book.getId());
    List<BookReview> reviews = null;
    BookReview myReview = null;
    if (isReader) {
        myReview = reviewDAO.getByReaderAndBook(reader.getId(), book.getId());
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String success = (String) request.getAttribute("success");
    String errorMsg = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>图书详情 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; padding-top: 65px; }
        .header { position: fixed; top: 0; left: 0; right: 0; z-index: 1000; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 12px 40px; display: flex; justify-content: space-between; align-items: center; color: white; box-shadow: 0 2px 15px rgba(0,0,0,0.1); }
        .header h1 { font-size: 22px; }
        .nav { display: flex; gap: 10px; align-items: center; }
        .nav-link { color: white; text-decoration: none; padding: 8px 16px; border-radius: 6px; background: rgba(255,255,255,0.15); font-size: 14px; transition: all 0.3s ease; }
        .nav-link:hover { background: rgba(255,255,255,0.25); }
        .container { max-width: 1000px; margin: 30px auto; padding: 0 20px; }
        .book-detail { background: white; border-radius: 15px; box-shadow: 0 5px 20px rgba(0,0,0,0.08); overflow: hidden; display: flex; }
        .book-cover { flex-shrink: 0; width: 260px; background: #f8f9fa; display: flex; align-items: center; justify-content: center; padding: 30px 20px; }
        .book-cover img { width: 200px; height: 280px; object-fit: cover; border-radius: 8px; box-shadow: 0 4px 14px rgba(0,0,0,0.15); }
        .book-cover .no-image { width: 200px; height: 280px; display: flex; align-items: center; justify-content: center; background: #e9ecef; color: #999; text-align: center; border-radius: 8px; }
        .book-info { flex: 1; padding: 35px 40px; }
        .book-title { font-size: 28px; font-weight: 600; color: #333; margin-bottom: 10px; }
        .book-author { font-size: 17px; color: #666; margin-bottom: 18px; }
        .info-row { display: flex; padding: 9px 0; border-bottom: 1px solid #f0f0f0; }
        .info-label { width: 90px; font-weight: 600; color: #888; font-size: 14px; }
        .info-value { flex: 1; color: #333; font-size: 14px; }
        .status-badge { display: inline-block; padding: 4px 12px; border-radius: 20px; font-size: 14px; font-weight: 600; }
        .status-available { background: #d4edda; color: #155724; }
        .status-unavailable { background: #f8d7da; color: #721c24; }
        .action-buttons { margin-top: 25px; display: flex; gap: 10px; flex-wrap: wrap; }
        .btn { padding: 10px 22px; border: none; border-radius: 6px; font-size: 14px; font-weight: 600; cursor: pointer; text-decoration: none; display: inline-block; }
        .btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
        .btn-primary:hover { opacity: 0.9; }
        .btn-secondary { background: #6c757d; color: white; }
        .btn-secondary:hover { background: #5a6268; }
        .btn-success { background: #28a745; color: white; }
        .btn-success:hover { background: #1e7e34; }
        .btn-warning { background: #f39c12; color: white; }
        .btn-warning:hover { background: #e67e22; }
        .btn-favorite { background: #e83e8c; color: white; }
        .btn-favorite:hover { opacity: 0.9; }
        .btn:disabled { background: #ccc; cursor: not-allowed; }

        .card { background: white; border-radius: 12px; box-shadow: 0 3px 14px rgba(0,0,0,0.06); padding: 25px; margin-top: 20px; }
        .card h3 { color: #333; font-size: 18px; margin-bottom: 15px; padding-bottom: 10px; border-bottom: 2px solid #667eea; display: inline-block; }
        .success-msg { background: #d4edda; color: #155724; padding: 10px 16px; border-radius: 6px; margin-bottom: 12px; }
        .error-msg { background: #f8d7da; color: #721c24; padding: 10px 16px; border-radius: 6px; margin-bottom: 12px; }

        /* 评分 */
        .rating-display { display: flex; align-items: center; gap: 10px; margin-top: 6px; }
        .stars-big { color: #f39c12; font-size: 22px; }
        .rating-value { color: #667eea; font-weight: 600; font-size: 15px; }

        /* 评论区 */
        .review-form { margin-top: 15px; padding: 15px; background: #f8f9fa; border-radius: 8px; }
        .rating-input { margin-bottom: 10px; display: flex; align-items: center; gap: 10px; }
        .rating-input select { padding: 6px 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        .review-form textarea { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 6px; font-size: 14px; resize: vertical; font-family: inherit; }
        .review-item { padding: 15px 0; border-bottom: 1px solid #f0f0f0; }
        .review-item:last-child { border-bottom: none; }
        .review-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
        .review-user { font-weight: 600; color: #333; font-size: 14px; }
        .review-date { color: #999; font-size: 12px; }
        .review-stars { color: #f39c12; font-size: 14px; margin-bottom: 6px; }
        .review-content { color: #555; line-height: 1.7; font-size: 14px; }
        .empty-tip { text-align: center; color: #888; padding: 30px; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <% if (isReader) { %>
                <a href="<%= request.getContextPath() %>/reader/home">读者中心</a>
                <a href="<%= request.getContextPath() %>/book/list" class="active">图书列表</a>
                <a href="<%= request.getContextPath() %>/reader/favorite">我的收藏</a>
                <a href="<%= request.getContextPath() %>/reader/reservation">预约管理</a>
                <a href="<%= request.getContextPath() %>/reader/review">我的评论</a>
                <a href="<%= request.getContextPath() %>/reader/ai" class="nav-ai">🤖 AI助手</a>
                <a href="<%= request.getContextPath() %>/reader/profile">个人资料</a>
                <span class="user-info">欢迎，<%= reader.getName() %></span>
            <% } else { %>
                <a href="<%= request.getContextPath() %>/book/list">图书管理</a>
                <a href="<%= request.getContextPath() %>/admin/manage">管理员管理</a>
                <a href="<%= request.getContextPath() %>/reader/manage">读者管理</a>
                <a href="<%= request.getContextPath() %>/borrow/records">借阅记录</a>
                <a href="<%= request.getContextPath() %>/admin/reservation">预约管理</a>
                <a href="<%= request.getContextPath() %>/admin/ai" class="nav-ai">🤖 AI助手</a>
                <span class="user-info">欢迎，<%= admin.getRealName() %></span>
            <% } %>
            <a href="<%= request.getContextPath() %>/logout" class="nav-logout">退出登录</a>
        </div>
    </div>

    <div class="container">
        <% if (success != null) { %><div class="success-msg"><%= success %></div><% } %>
        <% if (errorMsg != null) { %><div class="error-msg"><%= errorMsg %></div><% } %>

        <div class="book-detail">
            <div class="book-cover">
                <% 
                String detailCoverUrl = book.getCoverUrl();
                if (detailCoverUrl != null && !detailCoverUrl.trim().isEmpty()) {
                    if (!detailCoverUrl.startsWith("http") && !detailCoverUrl.startsWith("/")) {
                        detailCoverUrl = request.getContextPath() + "/" + detailCoverUrl;
                    }
                %>
                    <img src="<%= detailCoverUrl %>" alt="<%= book.getTitle() %>">
                <% } else { %>
                    <div class="no-image">暂无封面</div>
                <% } %>
            </div>
            <div class="book-info">
                <h2 class="book-title"><%= book.getTitle() %></h2>
                <p class="book-author">作者：<%= book.getAuthor() %></p>

                <div class="info-row">
                    <span class="info-label">ISBN：</span>
                    <span class="info-value"><%= book.getIsbn() != null ? book.getIsbn() : "-" %></span>
                </div>
                <div class="info-row">
                    <span class="info-label">出版社：</span>
                    <span class="info-value"><%= book.getPublisher() != null ? book.getPublisher() : "-" %></span>
                </div>
                <div class="info-row">
                    <span class="info-label">分类：</span>
                    <span class="info-value"><%= book.getCategory() != null ? book.getCategory() : "-" %></span>
                </div>
                <div class="info-row">
                    <span class="info-label">价格：</span>
                    <span class="info-value">¥<%= book.getPrice() %></span>
                </div>
                <div class="info-row">
                    <span class="info-label">库存：</span>
                    <span class="info-value" style="color: <%= book.getStock() > 0 ? "#27ae60" : "#e74c3c" %>; font-weight: 600;">
                        <%= book.getStock() %> 本
                    </span>
                </div>
                <div class="info-row">
                    <span class="info-label">状态：</span>
                    <span class="info-value">
                        <span class="status-badge <%= "available".equals(book.getStatus()) ? "status-available" : "status-unavailable" %>">
                            <%= "available".equals(book.getStatus()) ? "可借阅" : "不可借阅" %>
                        </span>
                    </span>
                </div>
                <div class="info-row">
                    <span class="info-label">平均评分：</span>
                    <span class="info-value">
                        <span style="color:#f39c12;">
                        <% double r = Math.round(avgRating * 10.0) / 10.0;
                           for (int i = 1; i <= 5; i++) { if (i <= (int)r) out.print("★"); else out.print("☆"); } %>
                        </span>
                        <span style="color:#667eea;font-weight:600;margin-left:8px;"><%= r %> 分</span>
                    </span>
                </div>

                <div class="action-buttons">
                    <% if (isReader) { %>
                        <!-- 读者端：库存>0显示预约按钮，库存=0显示暂无库存 -->
                        <% if (book.getStock() > 0 && "available".equals(book.getStatus())) { %>
                            <form method="get" action="<%= request.getContextPath() %>/reader/reservation" style="display:inline;">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="bookId" value="<%= book.getId() %>">
                                <button type="submit" class="btn btn-success">📅 预约</button>
                            </form>
                        <% } else { %>
                            <button class="btn btn-success" disabled>📅 暂无库存</button>
                        <% } %>
                        <form method="post" action="<%= request.getContextPath() %>/reader/favorite" style="display:inline;">
                            <input type="hidden" name="action" value="<%= isFavorited ? "delete" : "add" %>">
                            <input type="hidden" name="bookId" value="<%= book.getId() %>">
                            <button type="submit" class="btn btn-favorite"><%= isFavorited ? "★ 已收藏" : "☆ 收藏此书" %></button>
                        </form>
                        <a href="<%= request.getContextPath() %>/reader/ai" class="btn btn-primary">AI助手</a>
                    <% } else { %>
                        <% if (book.getStock() > 0 && "available".equals(book.getStatus())) { %>
                            <a href="<%= request.getContextPath() %>/borrow?bookId=<%= book.getId() %>" class="btn btn-success">确认借阅</a>
                        <% } %>
                        <a href="<%= request.getContextPath() %>/book/upload?id=<%= book.getId() %>" class="btn btn-warning">上传封面</a>
                        <a href="<%= request.getContextPath() %>/book/manage?action=edit&id=<%= book.getId() %>" class="btn btn-primary">编辑图书</a>
                    <% } %>
                    <a href="<%= request.getContextPath() %>/book/list" class="btn btn-secondary">返回列表</a>
                </div>
            </div>
        </div>

        <% if (book.getSummary() != null && !book.getSummary().isEmpty()) { %>
        <div class="card">
            <h3>📖 内容简介</h3>
            <p style="line-height: 1.8; color: #555; margin-top: 10px;"><%= book.getSummary() %></p>
        </div>
        <% } %>

        <div class="card">
            <h3>⭐ 读者评论</h3>
            <% if (isReader) { %>
                <div class="review-form">
                    <strong><%= myReview != null ? "更新我的评论" : "发表评论" %></strong>
                    <form method="post" action="<%= request.getContextPath() %>/reader/review" style="margin-top:10px;">
                        <input type="hidden" name="action" value="<%= myReview != null ? "update" : "add" %>">
                        <input type="hidden" name="bookId" value="<%= book.getId() %>">
                        <div class="rating-input">
                            <span>评分：</span>
                            <select name="rating">
                                <% int mr = myReview != null && myReview.getRating() != null ? myReview.getRating() : 5;
                                   for (int i = 5; i >= 1; i--) { %>
                                    <option value="<%= i %>" <%= i == mr ? "selected" : "" %>><%= i %> 星</option>
                                <% } %>
                            </select>
                        </div>
                        <textarea name="comment" rows="3" placeholder="分享您对这本书的看法..."><%= myReview != null ? myReview.getComment() : "" %></textarea>
                        <div style="margin-top: 10px; text-align: right;">
                            <button type="submit" class="btn btn-primary"><%= myReview != null ? "更新评论" : "提交评论" %></button>
                        </div>
                    </form>
                </div>
            <% } %>

            <% List<BookReview> allReviews = reviewDAO.listByBookId(book.getId());
               if (allReviews != null && !allReviews.isEmpty()) { %>
                <% for (BookReview rev : allReviews) { %>
                    <div class="review-item">
                        <div class="review-header">
                            <span class="review-user">读者 #<%= rev.getReaderId() %></span>
                            <span class="review-date"><%= rev.getCreateTime() != null ? sdf.format(rev.getCreateTime()) : "" %></span>
                        </div>
                        <div class="review-stars">
                            <% int rr = rev.getRating() != null ? rev.getRating() : 5;
                               for (int i = 1; i <= 5; i++) { out.print(i <= rr ? "★" : "☆"); } %>
                        </div>
                        <div class="review-content"><%= rev.getComment() != null ? rev.getComment() : "" %></div>
                    </div>
                <% } %>
            <% } else { %>
                <div class="empty-tip">暂无评论，快来第一个发表评论吧！</div>
            <% } %>
        </div>
    </div>
</body>
</html>




