package com.example.servlet;

import com.example.bean.Book;
import com.example.bean.BookRecommendation;
import com.example.bean.Reader;
import com.example.dao.NotificationDAO;
import com.example.service.QAService;
import com.example.service.RecommendationService;
import com.example.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/reader/ai")
public class ReaderAIServlet extends HttpServlet {

    private NotificationDAO notificationDAO = new NotificationDAO();
    private QAService qaService = new QAService();
    private RecommendationService recommendationService = new RecommendationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        int unread = notificationDAO.countUnread(reader.getId());
        req.setAttribute("unreadCount", unread);
        req.getRequestDispatcher("/reader_ai.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            resp.getWriter().write("{\"answer\":\"请先登录\"}");
            return;
        }

        String question = req.getParameter("question");
        String action = req.getParameter("action");

        PrintWriter out = resp.getWriter();

        if ("recommend".equals(action)) {
            handleRecommend(reader, out);
            return;
        }

        if ("summary".equals(action)) {
            String bookTitle = req.getParameter("bookTitle");
            handleSummary(bookTitle, out);
            return;
        }

        if ("qa".equals(action)) {
            handleQA(question, reader, out);
            return;
        }

        if ("hot".equals(action)) {
            handleHot(out);
            return;
        }

        out.write("{\"answer\":\"未知操作\"}");
    }

    private void handleRecommend(Reader reader, PrintWriter out) {
        List<Map<String, Object>> books = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT b.*, COALESCE(AVG(r.rating), 0) as avg_rating " +
                        "FROM `book` b LEFT JOIN `book_review` r ON b.id = r.book_id " +
                        "WHERE b.status = 'available' " +
                        "GROUP BY b.id ORDER BY b.borrow_count DESC, b.create_time DESC LIMIT 5";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> book = new HashMap<>();
                book.put("id", rs.getInt("id"));
                book.put("title", rs.getString("title"));
                book.put("author", rs.getString("author"));
                book.put("category", rs.getString("category"));
                book.put("coverUrl", rs.getString("cover_url"));
                book.put("rating", rs.getDouble("avg_rating"));
                book.put("summary", rs.getString("summary"));
                books.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"books\":[");
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) json.append(",");
            Map<String, Object> b = books.get(i);
            json.append("{\"id\":").append(b.get("id"))
                .append(",\"title\":\"").append(escapeJson((String) b.get("title"))).append("\"")
                .append(",\"author\":\"").append(escapeJson((String) b.get("author"))).append("\"")
                .append(",\"category\":\"").append(escapeJson((String) b.get("category"))).append("\"")
                .append(",\"coverUrl\":\"").append(escapeJson((String) b.get("coverUrl"))).append("\"")
                .append(",\"rating\":").append(String.format("%.1f", b.get("rating")))
                .append("}");
        }
        json.append("]}");
        out.write(json.toString());
    }

    private void handleSummary(String bookTitle, PrintWriter out) {
        String summary = "暂无摘要信息。";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT summary FROM `book` WHERE `title` LIKE ? ORDER BY `id` LIMIT 1";
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + bookTitle + "%");
            rs = ps.executeQuery();
            if (rs.next() && rs.getString("summary") != null && !rs.getString("summary").isEmpty()) {
                summary = rs.getString("summary");
            } else {
                summary = "《" + bookTitle + "》是一本值得阅读的书籍。建议您通过图书详情页了解更多信息，或亲自借阅阅读。";
            }
        } catch (Exception e) {
            summary = "《" + bookTitle + "》相关信息暂时无法获取，请稍后再试。";
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        out.write("{\"success\":true,\"summary\":\"" + escapeJson(summary) + "\"}");
    }

    private void handleHot(PrintWriter out) {
        List<Map<String, Object>> books = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT id, title, author, category, borrow_count, cover_url " +
                        "FROM `book` WHERE status = 'available' " +
                        "ORDER BY borrow_count DESC, create_time DESC LIMIT 8";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> book = new HashMap<>();
                book.put("id", rs.getInt("id"));
                book.put("title", rs.getString("title"));
                book.put("author", rs.getString("author"));
                book.put("category", rs.getString("category"));
                book.put("coverUrl", rs.getString("cover_url"));
                book.put("borrowCount", rs.getInt("borrow_count"));
                books.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"books\":[");
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) json.append(",");
            Map<String, Object> b = books.get(i);
            json.append("{\"id\":").append(b.get("id"))
                .append(",\"title\":\"").append(escapeJson((String) b.get("title"))).append("\"")
                .append(",\"author\":\"").append(escapeJson((String) b.get("author"))).append("\"")
                .append(",\"category\":\"").append(escapeJson((String) b.get("category"))).append("\"")
                .append(",\"coverUrl\":\"").append(escapeJson((String) b.get("coverUrl"))).append("\"")
                .append(",\"borrowCount\":").append(b.get("borrowCount"))
                .append("}");
        }
        json.append("]}");
        out.write(json.toString());
    }

    private void handleQA(String question, Reader reader, PrintWriter out) {
        StringBuilder json = new StringBuilder();
        
        try {
            // 使用个性化问答，包含读者真实数据
            String answer = qaService.personalizedConsultation(question, reader);
            
            List<BookRecommendation> recommendations = recommendationService.recommendByScenarioWithReason(question);
            
            json.append("{\"answer\":\"").append(escapeJson(answer)).append("\"");
            
            if (!recommendations.isEmpty()) {
                json.append(",\"recommendations\":[");
                for (int i = 0; i < recommendations.size(); i++) {
                    if (i > 0) json.append(",");
                    BookRecommendation rec = recommendations.get(i);
                    Book b = rec.getBook();
                    if (b != null) {
                        json.append("{\"id\":").append(b.getId())
                            .append(",\"title\":\"").append(escapeJson(b.getTitle())).append("\"")
                            .append(",\"author\":\"").append(escapeJson(b.getAuthor())).append("\"")
                            .append(",\"category\":\"").append(escapeJson(b.getCategory())).append("\"")
                            .append(",\"coverUrl\":\"").append(escapeJson(b.getCoverUrl())).append("\"")
                            .append(",\"summary\":\"").append(escapeJson(b.getSummary() != null ? b.getSummary() : "")).append("\"")
                            .append(",\"reason\":\"").append(escapeJson(rec.getReason())).append("\"")
                            .append(",\"score\":").append(rec.getScore())
                            .append("}");
                    }
                }
                json.append("]");
            }
            json.append("}");
        } catch (Exception e) {
            e.printStackTrace();
            json = new StringBuilder("{\"answer\":\"抱歉，服务暂时不可用，请稍后再试。\"}");
        }
        
        out.write(json.toString());
    }

    private List<Map<String, Object>> findRelatedBooks(String question) {
        List<Map<String, Object>> books = new ArrayList<>();
        if (question == null || question.trim().isEmpty()) {
            return books;
        }
        
        String q = question.toLowerCase();
        
        String category = null;
        if (q.contains("java") || q.contains("编程") || q.contains("程序") || q.contains("代码")) {
            category = "计算机";
        } else if (q.contains("小说") || q.contains("文学") || q.contains("故事")) {
            category = "文学";
        } else if (q.contains("历史") || q.contains("古代") || q.contains("文明")) {
            category = "历史";
        } else if (q.contains("科学") || q.contains("科普") || q.contains("自然")) {
            category = "科学";
        } else if (q.contains("经济") || q.contains("管理") || q.contains("商业")) {
            category = "经济";
        } else if (q.contains("心理") || q.contains("教育")) {
            category = "教育";
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql;
            if (category != null) {
                sql = "SELECT id, title, author, category, cover_url, summary " +
                      "FROM `book` WHERE status = 'available' AND category = ? ORDER BY borrow_count DESC LIMIT 3";
                ps = conn.prepareStatement(sql);
                ps.setString(1, category);
            } else {
                sql = "SELECT id, title, author, category, cover_url, summary " +
                      "FROM `book` WHERE status = 'available' ORDER BY borrow_count DESC LIMIT 3";
                ps = conn.prepareStatement(sql);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> book = new HashMap<>();
                book.put("id", rs.getInt("id"));
                book.put("title", rs.getString("title"));
                book.put("author", rs.getString("author"));
                book.put("category", rs.getString("category"));
                book.put("coverUrl", rs.getString("cover_url"));
                book.put("summary", rs.getString("summary") != null ? rs.getString("summary") : "");
                books.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return books;
    }

    private String generateAnswer(String question, Reader reader) {
        if (question == null || question.trim().isEmpty()) {
            return "请问有什么可以帮助您的吗？";
        }

        String q = question.toLowerCase();

        if (q.contains("借阅") || q.contains("借书") || q.contains("怎么借")) {
            return "您可以浏览图书列表，在图书详情页点击「立即借阅」按钮即可自助借阅。每位读者最多同时借阅5本图书。";
        }

        if (q.contains("归还") || q.contains("还书")) {
            return "在读者中心的「我的借阅」页面，可以看到您当前借阅中的图书。每本书右侧有「归还」按钮，点击即可完成归还。";
        }

        if (q.contains("续借") || q.contains("延期")) {
            return "在读者中心的「我的借阅」页面，每本借阅中的图书都有「续借」按钮。每本图书最多可续借2次，每次延长30天借阅时间。";
        }

        if (q.contains("预约") || q.contains("预定")) {
            return "当图书库存为0时，图书详情页会显示「预约此书」按钮，点击即可加入预约队列。当图书归还后会通知您。";
        }

        if (q.contains("收藏") || q.contains("书架")) {
            return "在图书详情页点击「收藏此书」按钮即可将图书加入您的个人书架。您可以在读者中心的「我的收藏」页面管理所有收藏图书。";
        }

        if (q.contains("密码") || q.contains("修改密码")) {
            return "请进入读者中心的「个人资料」页面，您可以在此修改您的登录密码。请确保新密码至少4位字符。";
        }

        if (q.contains("通知") || q.contains("消息")) {
            return "在读者中心的「消息通知」页面可以查看所有系统消息，包括借阅成功提醒、到期提醒、预约通知等。您可以一键标记所有消息为已读。";
        }

        if (q.contains("上限") || q.contains("最多") || q.contains("数量")) {
            return "每位读者最多同时借阅5本图书。如果您已达到借阅上限，请先归还部分图书后再借阅新的图书。";
        }

        if (q.contains("期限") || q.contains("多久") || q.contains("时间")) {
            return "图书默认借阅期限为30天。您可以在到期前申请续借，每本图书最多可续借2次，每次延长30天。";
        }

        if (q.contains("评价") || q.contains("评论") || q.contains("评分")) {
            return "您可以为已借阅过的图书撰写评论和评分。在读者中心的「我的评论」页面可以管理您的所有评论。评分范围为1-5星。";
        }

        if (q.contains("推荐") || q.contains("书") || q.contains("看什么") || q.contains("好看")) {
            return "根据您的需求，我为您推荐了一些相关书籍。您可以直接点击图书卡片查看详情并借阅。";
        }

        if (q.contains("你好") || q.contains("您好") || q.contains("hi") || q.contains("hello")) {
            return "您好！我是图书馆智能助手，很高兴为您服务。您可以问我关于借阅、还书、续借、推荐等问题，我会为您推荐相关书籍。";
        }

        if (q.contains("谢谢") || q.contains("感谢")) {
            return "不客气！祝您阅读愉快！如有其他问题随时咨询我。";
        }

        return "感谢您的提问。以下是常用功能：借阅图书、归还图书、续借、预约、收藏图书、修改密码、查看通知。您可以点击顶部导航栏访问对应页面，或继续向我提问。";
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\r", "")
                   .replace("\n", "\\n");
    }
}
