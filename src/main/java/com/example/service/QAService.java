package com.example.service;

import com.example.ai.AIClient;
import com.example.bean.Book;
import com.example.bean.BorrowRecord;
import com.example.bean.Reader;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.FavoriteDAO;
import com.example.dao.ReservationDAO;
import com.example.util.DBUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class QAService {
    private final AIClient aiClient;
    private final BookDAO bookDAO;
    private final BorrowRecordDAO borrowRecordDAO;
    private final FavoriteDAO favoriteDAO;
    private final ReservationDAO reservationDAO;
    
    public QAService() {
        this.aiClient = new AIClient();
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.favoriteDAO = new FavoriteDAO();
        this.reservationDAO = new ReservationDAO();
    }
    
    public String answerLibraryQuestion(String question) {
        String prompt = String.format("你是图书馆智能助手，专门回答图书馆相关问题。\n\n" +
            "【图书馆基本信息】\n" +
            "- 名称：智慧图书馆\n" +
            "- 开放时间：周一至周五 8:00-20:00，周六至周日 9:00-18:00\n" +
            "- 地址：市中心文化路168号\n\n" +
            "【借阅规则】\n" +
            "- 借阅期限：普通图书30天，可续借一次（延长30天）\n" +
            "- 借阅上限：每位读者最多借阅5本\n" +
            "- 续借方式：可在读者中心申请续借\n" +
            "- 逾期罚款：每天0.1元/本\n\n" +
            "【其他服务】\n" +
            "- 图书检索：可通过书名、作者、ISBN查询\n" +
            "- 座位预约：提前一天预约\n" +
            "- 自习室：免费开放，需刷读者证进入\n\n" +
            "请用简洁友好的语言回答以下问题：\n" +
            "%s", question);
        
        try {
            return aiClient.chat(prompt);
        } catch (IOException e) {
            e.printStackTrace();
            return "当前服务繁忙，请稍后再试。";
        }
    }
    
    public String searchBookInfo(String query) {
        List<Book> books = bookDAO.search(query, 1, 10);
        
        if (books.isEmpty()) {
            String prompt = String.format("图书馆中未找到与\"%s\"相关的图书。请提供该图书的详细信息描述。", query);
            try {
                return aiClient.chat(prompt);
            } catch (IOException e) {
                return "未找到相关图书信息。";
            }
        }
        
        StringBuilder result = new StringBuilder();
        result.append("找到以下图书：\n\n");
        
        for (Book book : books) {
            result.append("📚 ").append(book.getTitle()).append("\n");
            result.append("   作者：").append(book.getAuthor()).append("\n");
            result.append("   出版社：").append(book.getPublisher()).append("\n");
            result.append("   价格：¥").append(book.getPrice()).append("\n");
            result.append("   库存：").append(book.getStock()).append("本\n");
            result.append("   状态：").append("available".equals(book.getStatus()) ? "可借阅" : "不可借阅").append("\n\n");
        }
        
        return result.toString();
    }
    
    public String generalConsultation(String question) {
        String prompt = String.format("你是一位友善的图书管理员，请回答读者的咨询问题。\n\n" +
            "问题：%s\n\n" +
            "请用自然、友好的语言回答。", question);
        
        try {
            return aiClient.chat(prompt);
        } catch (IOException e) {
            e.printStackTrace();
            return "当前服务繁忙，请稍后再试。";
        }
    }
    
    /**
     * 带个性化上下文的智能问答
     * @param question 用户问题
     * @param reader 读者对象（可为null表示未登录）
     * @return AI回答
     */
    public String personalizedConsultation(String question, Reader reader) {
        StringBuilder contextBuilder = new StringBuilder();
        
        // 构建读者个人信息上下文
        if (reader != null) {
            contextBuilder.append("【读者信息】\n");
            contextBuilder.append("- 姓名：").append(reader.getName()).append("\n");
            contextBuilder.append("- 读者证号：").append(reader.getReaderNo()).append("\n");
            
            // 获取当前借阅信息 - 直接按状态查询，避免字段解析问题
            int borrowingCount = borrowRecordDAO.countBorrowingByReaderId(reader.getId());
            contextBuilder.append("- 当前借阅数量：").append(borrowingCount).append("本\n");
            contextBuilder.append("- 借阅上限：5本\n");
            
            if (borrowingCount > 0) {
                // 直接查询借阅中的图书及其详情
                List<String> borrowedBookInfo = new java.util.ArrayList<>();
                Connection conn = null;
                PreparedStatement ps = null;
                ResultSet rs = null;
                try {
                    conn = DBUtil.getConnection();
                    String sql = "SELECT b.`title`, br.`expected_return_time` FROM `borrow_record` br " +
                                "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                                "WHERE br.`reader_id` = ? AND br.`status` = 'borrowed'";
                    ps = conn.prepareStatement(sql);
                    ps.setInt(1, reader.getId());
                    rs = ps.executeQuery();
                    while (rs.next()) {
                        String title = rs.getString("title");
                        Object returnTime = rs.getObject("expected_return_time");
                        if (title != null) {
                            StringBuilder info = new StringBuilder("  · 《").append(title).append("》");
                            if (returnTime != null) {
                                info.append("（应还日期：").append(returnTime).append("）");
                            }
                            borrowedBookInfo.add(info.toString());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    DBUtil.closeAll(rs, ps, conn);
                }
                if (!borrowedBookInfo.isEmpty()) {
                    contextBuilder.append("- 正在借阅的图书：\n");
                    for (String info : borrowedBookInfo) {
                        contextBuilder.append(info).append("\n");
                    }
                }
            }
            
            // 获取预约信息 - 直接SQL查询
            int reservationCount = 0;
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM `reservation` WHERE `reader_id` = ? AND `status` = 'waiting'");
                ps.setInt(1, reader.getId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) reservationCount = rs.getInt(1);
                DBUtil.closeAll(rs, ps, conn);
            } catch (Exception e) { e.printStackTrace(); }
            contextBuilder.append("- 当前预约数量：").append(reservationCount).append("个\n");
            
            // 获取收藏信息 - 直接SQL查询，包含书名、库存、可借阅状态
            int favoriteCount = 0;
            List<String> favoriteInfo = new java.util.ArrayList<>();
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.`title`, b.`author`, b.`stock`, b.`status` FROM `favorite` f " +
                    "LEFT JOIN `book` b ON f.`book_id` = b.`id` " +
                    "WHERE f.`reader_id` = ? ORDER BY f.`create_time` DESC");
                ps.setInt(1, reader.getId());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    favoriteCount++;
                    String title = rs.getString("title");
                    String author = rs.getString("author");
                    int stock = rs.getInt("stock");
                    String status = rs.getString("status");
                    if (title != null) {
                        StringBuilder info = new StringBuilder("  · 《").append(title).append("》");
                        if (author != null) info.append("（").append(author).append("）");
                        info.append(" - ").append("available".equals(status) ? "可借阅" : "不可借阅");
                        info.append(" 库存：").append(stock > 0 ? stock + "册" : "已无库存");
                        if (stock > 0 && "available".equals(status)) {
                            info.append("【可立即借阅】");
                        } else {
                            info.append("【暂不可借】");
                        }
                        favoriteInfo.add(info.toString());
                    }
                }
                DBUtil.closeAll(rs, ps, conn);
            } catch (Exception e) { e.printStackTrace(); }
            contextBuilder.append("- 收藏图书数量：").append(favoriteCount).append("本\n");
            if (!favoriteInfo.isEmpty()) {
                contextBuilder.append("- 收藏的图书（含实时库存）：\n");
                for (String info : favoriteInfo) {
                    contextBuilder.append(info).append("\n");
                }
            }
            
            // 获取历史借阅类别分析 - 直接SQL查询
            Map<String, Long> categoryCount = new java.util.HashMap<>();
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.`category`, COUNT(*) as cnt FROM `borrow_record` br " +
                    "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                    "WHERE br.`reader_id` = ? AND b.`category` IS NOT NULL " +
                    "GROUP BY b.`category` ORDER BY cnt DESC LIMIT 5");
                ps.setInt(1, reader.getId());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String cat = rs.getString("category");
                    long cnt = rs.getLong("cnt");
                    if (cat != null) categoryCount.put(cat, cnt);
                }
                DBUtil.closeAll(rs, ps, conn);
            } catch (Exception e) { e.printStackTrace(); }
            
            if (!categoryCount.isEmpty()) {
                contextBuilder.append("- 历史借阅偏好：");
                categoryCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(3)
                    .forEach(e -> contextBuilder.append(e.getKey()).append("类(").append(e.getValue()).append("次)、"));
                contextBuilder.append("\n");
            }
            
            // 获取历史借阅记录 - 列出所有借阅过的书名（包含已归还）
            List<String> borrowHistory = new java.util.ArrayList<>();
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.`title`, b.`author`, br.`status`, br.`borrow_time`, br.`return_time` " +
                    "FROM `borrow_record` br " +
                    "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                    "WHERE br.`reader_id` = ? ORDER BY br.`borrow_time` DESC");
                ps.setInt(1, reader.getId());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String title = rs.getString("title");
                    String author = rs.getString("author");
                    String status = rs.getString("status");
                    Object borrowTime = rs.getObject("borrow_time");
                    Object returnTime = rs.getObject("return_time");
                    if (title != null) {
                        StringBuilder info = new StringBuilder("  · 《").append(title).append("》");
                        if (author != null) info.append("（").append(author).append("）");
                        info.append(" - ").append("borrowed".equals(status) ? "借阅中" : "已归还");
                        if (borrowTime != null) info.append(" 借阅时间：").append(borrowTime);
                        if (returnTime != null) info.append(" 归还时间：").append(returnTime);
                        borrowHistory.add(info.toString());
                    }
                }
                DBUtil.closeAll(rs, ps, conn);
            } catch (Exception e) { e.printStackTrace(); }
            
            if (!borrowHistory.isEmpty()) {
                contextBuilder.append("- 所有借阅记录（按时间倒序）：\n");
                for (String info : borrowHistory) {
                    contextBuilder.append(info).append("\n");
                }
            }
            
            // 获取评论信息 - 直接SQL查询
            int reviewCount = 0;
            List<String> reviewInfo = new java.util.ArrayList<>();
            try {
                Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.`title`, r.`rating`, r.`content`, r.`create_time` FROM `book_review` r " +
                    "LEFT JOIN `book` b ON r.`book_id` = b.`id` " +
                    "WHERE r.`reader_id` = ? ORDER BY r.`create_time` DESC");
                ps.setInt(1, reader.getId());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    reviewCount++;
                    String title = rs.getString("title");
                    int rating = rs.getInt("rating");
                    String content = rs.getString("content");
                    if (title != null) {
                        StringBuilder info = new StringBuilder("  · 《").append(title).append("》");
                        info.append("（评分：").append(rating).append("星）");
                        if (content != null && content.length() > 0) {
                            info.append(" ").append(content.length() > 20 ? content.substring(0, 20) + "..." : content);
                        }
                        reviewInfo.add(info.toString());
                    }
                }
                DBUtil.closeAll(rs, ps, conn);
            } catch (Exception e) { e.printStackTrace(); }
            
            contextBuilder.append("- 评论数量：").append(reviewCount).append("条\n");
            if (!reviewInfo.isEmpty()) {
                contextBuilder.append("- 评论过的图书：\n");
                for (String info : reviewInfo) {
                    contextBuilder.append(info).append("\n");
                }
            }
            
            contextBuilder.append("\n");
        }
        
        // 构建图书馆统计信息
        contextBuilder.append("【图书馆统计信息】\n");
        
        // 图书总数 - 使用简单查询方式
        int totalBooks = 0;
        int availableBooks = 0;
        int totalStock = 0;
        try {
            Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) as total, SUM(CASE WHEN status = 'available' THEN 1 ELSE 0 END) as available, SUM(stock) as total_stock FROM book");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                totalBooks = rs.getInt("total");
                availableBooks = rs.getInt("available");
                totalStock = rs.getInt("total_stock");
            }
            DBUtil.closeAll(rs, ps, conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        contextBuilder.append("- 馆藏图书总数：").append(totalBooks).append("种\n");
        contextBuilder.append("- 可借阅图书：").append(availableBooks).append("种\n");
        contextBuilder.append("- 图书总库存：").append(totalStock).append("册\n");
        
        // 热门图书
        List<Book> hotBooks = bookDAO.listHot(5);
        if (!hotBooks.isEmpty()) {
            contextBuilder.append("- 最受欢迎图书TOP5：\n");
            for (int i = 0; i < hotBooks.size(); i++) {
                Book book = hotBooks.get(i);
                contextBuilder.append("  ").append(i + 1).append(". 《").append(book.getTitle())
                    .append("》- 借阅").append(book.getBorrowCount() != null ? book.getBorrowCount() : 0).append("次\n");
            }
        }
        
        // 热门类别
        Map<String, Long> hotCategories = bookDAO.listAll().stream()
            .filter(b -> b.getCategory() != null)
            .collect(Collectors.groupingBy(Book::getCategory, Collectors.counting()));
        if (!hotCategories.isEmpty()) {
            contextBuilder.append("- 热门图书类别：");
            hotCategories.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> contextBuilder.append(e.getKey()).append("、"));
            contextBuilder.append("\n");
        }
        
        contextBuilder.append("\n");
        
        // 借阅规则
        contextBuilder.append("【借阅规则】\n");
        contextBuilder.append("- 借阅期限：30天/本\n");
        contextBuilder.append("- 借阅上限：5本/人\n");
        contextBuilder.append("- 续借次数：最多2次/本\n");
        contextBuilder.append("- 续借时长：每次30天\n");
        contextBuilder.append("- 预约规则：库存为0时可预约，到书后保留3天\n");
        contextBuilder.append("- 逾期罚款：0.1元/天/本\n");
        
        contextBuilder.append("\n【用户问题】\n").append(question);
        
        String prompt = String.format("你是一位友善的图书馆智能助手。请根据以下真实数据信息回答用户的问题。\n\n" +
            "%s\n\n" +
            "回答要求：\n" +
            "1. 如果涉及具体数量或数据，请使用上述提供的真实数据\n" +
            "2. 如果用户询问自己的借阅情况，请结合读者的个人信息回答\n" +
            "3. 如果询问热门图书或推荐，请基于图书馆的真实统计数据\n" +
            "4. 回答要亲切友好，像朋友之间的对话\n" +
            "5. 如果用户问题超出图书馆范围（如天气、新闻等），请礼貌地引导回到图书馆话题\n", 
            contextBuilder.toString());
        
        try {
            return aiClient.chat(prompt);
        } catch (IOException e) {
            e.printStackTrace();
            return "当前服务繁忙，请稍后再试。";
        }
    }
}