package com.example.service;

import com.example.ai.AIClient;
import com.example.bean.Book;
import com.example.bean.BorrowRecord;
import com.example.bean.Reader;
import com.example.bean.Reservation;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.ReaderDAO;
import com.example.dao.ReservationDAO;
import com.example.util.DBUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminQAService {
    
    private final AIClient aiClient;
    private final BookDAO bookDAO;
    private final BorrowRecordDAO borrowRecordDAO;
    private final ReaderDAO readerDAO;
    private final ReservationDAO reservationDAO;
    
    public AdminQAService() {
        this.aiClient = new AIClient();
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.readerDAO = new ReaderDAO();
        this.reservationDAO = new ReservationDAO();
    }
    
    public String answerAdminQuestion(String question) {
        StringBuilder contextBuilder = new StringBuilder();
        
        contextBuilder.append("你是专业的图书馆管理员助手，基于真实数据库回答问题。\n\n");
        contextBuilder.append("【图书馆实时统计数据】\n");
        
        int totalBooks = 0, totalStock = 0, availableBooks = 0, availableStock = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) as book_count, SUM(stock) as total_stock, " +
                "SUM(CASE WHEN status = 'available' THEN 1 ELSE 0 END) as available_count, " +
                "SUM(CASE WHEN status = 'available' THEN stock ELSE 0 END) as available_stock " +
                "FROM book");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                totalBooks = rs.getInt("book_count");
                totalStock = rs.getInt("total_stock");
                availableBooks = rs.getInt("available_count");
                availableStock = rs.getInt("available_stock");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        contextBuilder.append("图书总数:").append(totalBooks).append("种,");
        contextBuilder.append("总库存:").append(totalStock).append("册,");
        contextBuilder.append("可借阅:").append(availableBooks).append("种(").append(availableStock).append("册)\n");
        
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT category, COUNT(*) as cnt, SUM(stock) as stk FROM book WHERE category IS NOT NULL GROUP BY category");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                contextBuilder.append("分类[").append(rs.getString("category")).append("]:")
                    .append(rs.getInt("cnt")).append("种").append(rs.getInt("stk")).append("册;");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        contextBuilder.append("\n");
        
        int totalBorrows = 0, currentBorrowing = 0, overdueCount = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'borrowed' THEN 1 ELSE 0 END) as borrowing, " +
                "SUM(CASE WHEN status = 'borrowed' AND expected_return_time < NOW() THEN 1 ELSE 0 END) as overdue " +
                "FROM borrow_record");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                totalBorrows = rs.getInt("total");
                currentBorrowing = rs.getInt("borrowing");
                overdueCount = rs.getInt("overdue");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        contextBuilder.append("累计借阅:").append(totalBorrows).append("条,");
        contextBuilder.append("当前借阅中:").append(currentBorrowing).append("本,");
        contextBuilder.append("逾期:").append(overdueCount).append("本\n");
        
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT b.title, b.author, COALESCE(br.cnt, 0) as borrows, b.stock, b.status " +
                "FROM book b LEFT JOIN (SELECT book_id, COUNT(*) as cnt FROM borrow_record GROUP BY book_id) br " +
                "ON b.id = br.book_id ORDER BY borrows DESC LIMIT 10");
            ResultSet rs = ps.executeQuery();
            int idx = 1;
            while (rs.next()) {
                contextBuilder.append("热门").append(idx++).append(":《").append(rs.getString("title"))
                    .append("》").append(rs.getString("author")).append(",借阅")
                    .append(rs.getInt("borrows")).append("次,库存").append(rs.getInt("stock"))
                    .append(",")
                    .append("available".equals(rs.getString("status")) ? "可借" : "不可借").append(";");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        contextBuilder.append("\n");
        
        int readerTotal = 0, activeReaders = 0, readersWithBorrowing = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) as total, SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active FROM reader");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                readerTotal = rs.getInt("total");
                activeReaders = rs.getInt("active");
            }
            DBUtil.closeAll(rs, ps, null);
            
            PreparedStatement ps2 = conn.prepareStatement(
                "SELECT COUNT(DISTINCT reader_id) as active_borrowers FROM borrow_record WHERE status = 'borrowed'");
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) readersWithBorrowing = rs2.getInt("active_borrowers");
            DBUtil.closeAll(rs2, ps2, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        contextBuilder.append("读者总数:").append(readerTotal).append("人,");
        contextBuilder.append("活跃读者:").append(activeReaders).append("人,");
        contextBuilder.append("有借阅读者:").append(readersWithBorrowing).append("人\n");
        
        int resvTotal = 0, resvWaiting = 0, resvReady = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as waiting, " +
                "SUM(CASE WHEN status = 'confirmed' THEN 1 ELSE 0 END) as ready " +
                "FROM reservation");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resvTotal = rs.getInt("total");
                resvWaiting = rs.getInt("waiting");
                resvReady = rs.getInt("ready");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        contextBuilder.append("预约总数:").append(resvTotal).append("个,");
        contextBuilder.append("等待中:").append(resvWaiting).append("个,");
        contextBuilder.append("已到书:").append(resvReady).append("个\n");
        
        int todayBorrows = 0, todayReturns = 0, todayReservations = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps1 = conn.prepareStatement(
                "SELECT COUNT(*) FROM borrow_record WHERE DATE(borrow_time) = CURDATE()");
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) todayBorrows = rs1.getInt(1);
            DBUtil.closeAll(rs1, ps1, null);
            
            PreparedStatement ps2 = conn.prepareStatement(
                "SELECT COUNT(*) FROM borrow_record WHERE DATE(return_time) = CURDATE()");
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) todayReturns = rs2.getInt(1);
            DBUtil.closeAll(rs2, ps2, null);
            
            PreparedStatement ps3 = conn.prepareStatement(
                "SELECT COUNT(*) FROM reservation WHERE DATE(request_time) = CURDATE()");
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) todayReservations = rs3.getInt(1);
            DBUtil.closeAll(rs3, ps3, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        contextBuilder.append("今日借阅:").append(todayBorrows).append("本,");
        contextBuilder.append("今日归还:").append(todayReturns).append("本,");
        contextBuilder.append("今日预约:").append(todayReservations).append("个\n");
        
        List<Book> relatedBooks = searchBooksByKeyword(question);
        if (!relatedBooks.isEmpty()) {
            contextBuilder.append("\n相关书籍:");
            for (int i = 0; i < Math.min(relatedBooks.size(), 10); i++) {
                Book b = relatedBooks.get(i);
                contextBuilder.append("《").append(b.getTitle()).append("》")
                    .append(b.getAuthor()).append(",库存").append(b.getStock())
                    .append(",").append("available".equals(b.getStatus()) ? "可借" : "不可借").append(";");
            }
        }
        
        contextBuilder.append("\n问题:").append(question);
        
        String prompt = contextBuilder.toString();
        
        for (int retry = 0; retry < 3; retry++) {
            try {
                return aiClient.chat(prompt);
            } catch (IOException e) {
                e.printStackTrace();
                if (retry < 2) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        
        return buildFallbackAnswer(question, totalBooks, totalStock, availableBooks, availableStock, 
            totalBorrows, currentBorrowing, overdueCount, readerTotal, activeReaders, relatedBooks);
    }
    
    private List<Book> searchBooksByKeyword(String question) {
        List<Book> books = new ArrayList<>();
        
        String[] keywords = extractKeywords(question);
        if (keywords.length == 0) {
            return books;
        }
        
        StringBuilder likePattern = new StringBuilder();
        for (int i = 0; i < keywords.length; i++) {
            if (i > 0) likePattern.append(" OR ");
            likePattern.append("title LIKE ? OR author LIKE ? OR category LIKE ?");
        }
        
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT id, title, author, stock, status, category FROM book WHERE " + likePattern + " ORDER BY stock DESC LIMIT 10";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            int paramIdx = 1;
            for (String keyword : keywords) {
                String pattern = "%" + keyword + "%";
                ps.setString(paramIdx++, pattern);
                ps.setString(paramIdx++, pattern);
                ps.setString(paramIdx++, pattern);
            }
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setStock(rs.getInt("stock"));
                book.setStatus(rs.getString("status"));
                book.setCategory(rs.getString("category"));
                books.add(book);
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return books;
    }
    
    private String[] extractKeywords(String question) {
        List<String> keywords = new ArrayList<>();
        
        String q = question.toLowerCase();
        
        if (q.contains("java")) keywords.add("Java");
        if (q.contains("python")) keywords.add("Python");
        if (q.contains("javascript") || q.contains("js")) keywords.add("JavaScript");
        if (q.contains("c++") || q.contains("cpp")) keywords.add("C++");
        if (q.contains("c#") || q.contains("csharp")) keywords.add("C#");
        if (q.contains("数据结构")) keywords.add("数据结构");
        if (q.contains("算法")) keywords.add("算法");
        if (q.contains("操作系统")) keywords.add("操作系统");
        if (q.contains("计算机网络")) keywords.add("计算机网络");
        if (q.contains("数据库")) keywords.add("数据库");
        if (q.contains("编程")) keywords.add("编程");
        if (q.contains("程序设计")) keywords.add("程序设计");
        
        if (q.contains("历史") || q.contains("古代") || q.contains("文明")) keywords.add("历史");
        if (q.contains("文学") || q.contains("小说") || q.contains("故事")) keywords.add("文学");
        if (q.contains("经济") || q.contains("管理") || q.contains("商业")) keywords.add("经济");
        if (q.contains("心理") || q.contains("教育")) keywords.add("教育");
        if (q.contains("科学") || q.contains("科普") || q.contains("自然")) keywords.add("科学");
        if (q.contains("哲学")) keywords.add("哲学");
        if (q.contains("艺术")) keywords.add("艺术");
        if (q.contains("传记")) keywords.add("传记");
        if (q.contains("散文")) keywords.add("散文");
        
        if (q.contains("明朝") || q.contains("明代")) keywords.add("明朝");
        if (q.contains("清朝") || q.contains("清代")) keywords.add("清朝");
        if (q.contains("唐朝") || q.contains("唐代")) keywords.add("唐朝");
        if (q.contains("宋朝") || q.contains("宋代")) keywords.add("宋朝");
        if (q.contains("三国")) keywords.add("三国");
        if (q.contains("红楼梦")) keywords.add("红楼梦");
        if (q.contains("三国演义")) keywords.add("三国演义");
        if (q.contains("水浒传")) keywords.add("水浒传");
        if (q.contains("西游记")) keywords.add("西游记");
        
        if (q.contains("数学")) keywords.add("数学");
        if (q.contains("物理")) keywords.add("物理");
        if (q.contains("化学")) keywords.add("化学");
        if (q.contains("生物")) keywords.add("生物");
        
        if (q.contains("设计")) keywords.add("设计");
        if (q.contains("摄影")) keywords.add("摄影");
        if (q.contains("音乐")) keywords.add("音乐");
        
        return keywords.toArray(new String[0]);
    }
    
    private String buildFallbackAnswer(String question, int totalBooks, int totalStock, 
            int availableBooks, int availableStock, int totalBorrows, int currentBorrowing, 
            int overdueCount, int readerTotal, int activeReaders, List<Book> relatedBooks) {
        
        String q = question.toLowerCase();
        
        if (q.contains("多少") && q.contains("书")) {
            return String.format("图书馆馆藏图书共 %d 种，总库存 %d 册，其中可借阅 %d 种（%d 册）。",
                totalBooks, totalStock, availableBooks, availableStock);
        }
        
        if (q.contains("借阅") && q.contains("记录")) {
            return String.format("累计借阅记录 %d 条，当前借阅中 %d 本，逾期未还 %d 本。",
                totalBorrows, currentBorrowing, overdueCount);
        }
        
        if (q.contains("读者")) {
            return String.format("注册读者总数 %d 人，活跃读者 %d 人。", readerTotal, activeReaders);
        }
        
        if (!relatedBooks.isEmpty()) {
            StringBuilder sb = new StringBuilder("为您找到以下相关书籍：\n");
            for (int i = 0; i < relatedBooks.size(); i++) {
                Book b = relatedBooks.get(i);
                sb.append(i + 1).append(". 《").append(b.getTitle()).append("》")
                    .append("（").append(b.getAuthor()).append("）")
                    .append(" - 分类：").append(b.getCategory())
                    .append(" - 库存").append(b.getStock()).append("册")
                    .append(" - ").append("available".equals(b.getStatus()) ? "可借阅" : "不可借阅").append("\n");
            }
            return sb.toString();
        }
        
        if (q.contains("推荐")) {
            StringBuilder sb = new StringBuilder("热门推荐书籍：\n");
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.title, b.author, b.stock, b.status, b.category, COALESCE(br.cnt, 0) as borrows " +
                    "FROM book b LEFT JOIN (SELECT book_id, COUNT(*) as cnt FROM borrow_record GROUP BY book_id) br " +
                    "ON b.id = br.book_id WHERE b.status = 'available' ORDER BY borrows DESC LIMIT 5");
                ResultSet rs = ps.executeQuery();
                int idx = 1;
                while (rs.next()) {
                    sb.append(idx++).append(". 《").append(rs.getString("title")).append("》")
                        .append("（").append(rs.getString("author")).append("）")
                        .append(" - 分类：").append(rs.getString("category"))
                        .append(" - 借阅").append(rs.getInt("borrows")).append("次")
                        .append(" - 库存").append(rs.getInt("stock")).append("册\n");
                }
                DBUtil.closeAll(rs, ps, conn);
                return sb.toString();
            } catch (Exception e) {
                return "推荐信息暂时无法获取。";
            }
        }
        
        StringBuilder sb = new StringBuilder("根据您的问题，我为您搜索了相关书籍，但暂未找到匹配的结果。\n");
        sb.append("图书馆当前有 ").append(totalBooks).append(" 种图书（").append(totalStock).append(" 册），\n");
        sb.append("您可以尝试搜索以下分类：历史、文学、计算机、经济、科学等。");
        return sb.toString();
    }
}