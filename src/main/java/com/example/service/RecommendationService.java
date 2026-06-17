package com.example.service;

import com.example.ai.AIClient;
import com.example.bean.Book;
import com.example.bean.BookRecommendation;
import com.example.bean.BorrowRecord;
import com.example.bean.Reader;
import com.example.bean.RecommendationLog;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.ReaderDAO;
import com.example.dao.RecommendationLogDAO;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 智能推荐服务优化版
 * 支持缓存、推荐理由生成、效果追踪
 */
public class RecommendationService {
    private final AIClient aiClient;
    private final BookDAO bookDAO;
    private final BorrowRecordDAO borrowRecordDAO;
    private final ReaderDAO readerDAO;
    private final RecommendationLogDAO recommendationLogDAO;
    
    // 推荐结果缓存
    private final Map<String, CachedRecommendation> recommendationCache = new ConcurrentHashMap<>();
    private static final long CACHE_EXPIRE_MS = 30 * 60 * 1000; // 30分钟过期
    
    public RecommendationService() {
        this.aiClient = new AIClient();
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.readerDAO = new ReaderDAO();
        this.recommendationLogDAO = new RecommendationLogDAO();
    }
    
    /**
     * 基于读者ID的智能推荐（带推荐理由）
     */
    public List<BookRecommendation> recommendByReaderIdWithReason(int readerId) {
        Reader reader = readerDAO.getById(readerId);
        if (reader == null) {
            return convertToRecommendations(bookDAO.listHot(5), "hot");
        }
        
        List<BorrowRecord> borrowHistory = borrowRecordDAO.getByReaderId(readerId);
        
        // 如果没有借阅历史，返回新书推荐
        if (borrowHistory.isEmpty()) {
            return convertToRecommendations(bookDAO.listNew(5), "new");
        }
        
        // 构建借阅历史分析
        StringBuilder historyBuilder = new StringBuilder();
        historyBuilder.append("读者借阅历史分析：\n");
        
        Map<String, Integer> categoryCount = new HashMap<>();
        List<String> authorList = new ArrayList<>();
        
        for (BorrowRecord record : borrowHistory) {
            Book book = bookDAO.getById(record.getBookId());
            if (book != null) {
                historyBuilder.append("- 《").append(book.getTitle())
                    .append("》作者：").append(book.getAuthor());
                if (book.getCategory() != null) {
                    historyBuilder.append("，分类：").append(book.getCategory());
                    categoryCount.merge(book.getCategory(), 1, Integer::sum);
                }
                historyBuilder.append("\n");
                authorList.add(book.getAuthor());
            }
        }
        
        // 统计兴趣分布
        historyBuilder.append("\n兴趣分布：");
        categoryCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(3)
            .forEach(e -> historyBuilder.append(e.getKey()).append("(").append(e.getValue()).append("本)、"));
        
        String prompt = historyBuilder.toString() + "\n\n" +
            "请根据以上分析推荐5本图书，格式如下（严格按此格式，不要其他内容）：\n" +
            "书名|推荐理由|匹配度(0-1之间的数字)\n" +
            "例如：\n" +
            "深入理解计算机系统|您对系统编程有兴趣，这是经典系统入门书籍|0.95\n";
        
        try {
            String response = aiClient.chat(prompt);
            List<BookRecommendation> recommendations = parseRecommendationResponse(response, "history");
            
            // 如果AI推荐不足5本，补充热门图书
            if (recommendations.size() < 5) {
                List<Book> hotBooks = bookDAO.listHot(5 - recommendations.size());
                for (Book book : hotBooks) {
                    boolean exists = recommendations.stream()
                        .anyMatch(r -> r.getBook().getId().equals(book.getId()));
                    if (!exists) {
                        recommendations.add(new BookRecommendation(book, "热门推荐", 0.8, "hot"));
                    }
                }
            }
            
            // 记录推荐日志
            for (BookRecommendation rec : recommendations) {
                logRecommendation(readerId, rec);
            }
            
            return recommendations;
        } catch (IOException e) {
            e.printStackTrace();
            return convertToRecommendations(bookDAO.listHot(5), "hot");
        }
    }
    
    /**
     * 基于图书的相似推荐（带推荐理由）
     */
    public List<BookRecommendation> recommendByBookWithReason(String bookTitle) {
        Book book = bookDAO.search(bookTitle, 1, 1).stream().findFirst().orElse(null);
        String categoryInfo = book != null && book.getCategory() != null ? book.getCategory() : "通用技术";
        String authorInfo = book != null ? book.getAuthor() : "";
        
        String prompt = String.format("请推荐5本与《%s》相似的书籍，作者：%s。\n\n" +
            "格式要求（严格按此格式，不要其他内容）：\n" +
            "书名|推荐理由|匹配度(0-1之间的数字)\n" +
            "例如：\n" +
            "算法导论|与本书同为算法经典，难度相当|0.92\n", bookTitle, authorInfo);
        
        try {
            String response = aiClient.chat(prompt);
            List<BookRecommendation> recommendations = parseRecommendationResponse(response, "similar");
            
            if (recommendations.size() < 5) {
                List<Book> categoryBooks = book != null && book.getCategory() != null
                    ? bookDAO.listByCategory(book.getCategory(), 1, 5 - recommendations.size())
                    : bookDAO.listHot(5 - recommendations.size());
                for (Book b : categoryBooks) {
                    boolean exists = recommendations.stream()
                        .anyMatch(r -> r.getBook().getId().equals(b.getId()));
                    if (!exists) {
                        recommendations.add(new BookRecommendation(b, "同类别推荐", 0.75, "similar"));
                    }
                }
            }
            
            return recommendations;
        } catch (IOException e) {
            e.printStackTrace();
            return convertToRecommendations(bookDAO.listHot(5), "hot");
        }
    }
    
    /**
     * 场景化推荐（带推荐理由）
     */
    public List<BookRecommendation> recommendByScenarioWithReason(String scenario) {
        // 检查缓存
        String cacheKey = "scenario:" + scenario;
        CachedRecommendation cached = recommendationCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.getRecommendations();
        }
        
        String prompt = String.format("请为以下场景推荐5本相关书籍：\"%s\"\n\n" +
            "要求：\n" +
            "1. 推荐相关的技术书籍或学习资料\n" +
            "2. 按学习路径或重要性排序\n" +
            "格式要求（严格按此格式，不要其他内容）：\n" +
            "书名|推荐理由|匹配度(0-1之间的数字)\n" +
            "例如：\n" +
            "Python编程：从入门到实践|入门Python的经典教程|0.95\n", scenario);
        
        try {
            String response = aiClient.chat(prompt);
            List<BookRecommendation> recommendations = parseRecommendationResponse(response, "scenario");
            
            // 缓存结果
            recommendationCache.put(cacheKey, new CachedRecommendation(recommendations));
            
            return recommendations;
        } catch (IOException e) {
            e.printStackTrace();
            return convertToRecommendations(bookDAO.listHot(5), "hot");
        }
    }
    
    /**
     * 热门图书推荐
     */
    public List<BookRecommendation> recommendHot(int limit) {
        List<Book> hotBooks = bookDAO.listHot(limit);
        return convertToRecommendations(hotBooks, "hot");
    }
    
    /**
     * 新书推荐
     */
    public List<BookRecommendation> recommendNew(int limit) {
        List<Book> newBooks = bookDAO.listNew(limit);
        return convertToRecommendations(newBooks, "new");
    }
    
    /**
     * 随机推荐
     */
    public List<BookRecommendation> recommendRandom(int limit) {
        List<Book> randomBooks = bookDAO.listRandom(limit);
        return convertToRecommendations(randomBooks, "random");
    }
    
    /**
     * 解析AI返回的推荐结果
     */
    private List<BookRecommendation> parseRecommendationResponse(String response, String recommendType) {
        List<BookRecommendation> recommendations = new ArrayList<>();
        String[] lines = response.split("\n");
        
        Pattern pattern = Pattern.compile("^(.+?)\\|(.+?)\\|([\\d.]+)$");
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) {
                String bookName = matcher.group(1).trim()
                    .replaceAll("^[\\d.、]+", "")  // 去除序号
                    .replaceAll("^[《\"]+", "")
                    .replaceAll("[》\"]+$", "");
                String reason = matcher.group(2).trim();
                double score;
                try {
                    score = Double.parseDouble(matcher.group(3).trim());
                } catch (NumberFormatException e) {
                    score = 0.8;
                }
                
                // 搜索匹配的图书
                List<Book> books = bookDAO.search(bookName, 1, 1);
                if (!books.isEmpty()) {
                    recommendations.add(new BookRecommendation(
                        books.get(0),
                        reason,
                        score,
                        recommendType
                    ));
                } else {
                    // 如果没有精确匹配，搜索部分匹配
                    List<Book> partialBooks = bookDAO.search(bookName.split(" ")[0], 1, 1);
                    if (!partialBooks.isEmpty()) {
                        recommendations.add(new BookRecommendation(
                            partialBooks.get(0),
                            reason,
                            score * 0.9,  // 部分匹配降低分数
                            recommendType
                        ));
                    }
                }
            }
        }
        
        return recommendations;
    }
    
    /**
     * 转换为BookRecommendation列表
     */
    private List<BookRecommendation> convertToRecommendations(List<Book> books, String recommendType) {
        List<BookRecommendation> recommendations = new ArrayList<>();
        String reason = getReasonForType(recommendType);
        
        for (Book book : books) {
            recommendations.add(new BookRecommendation(book, reason, 0.8, recommendType));
        }
        return recommendations;
    }
    
    /**
     * 获取推荐类型的默认理由
     */
    private String getReasonForType(String recommendType) {
        switch (recommendType) {
            case "hot": return "热门推荐";
            case "new": return "新书上架";
            case "random": return "猜你喜欢";
            case "scenario": return "场景推荐";
            case "similar": return "相似推荐";
            default: return "系统推荐";
        }
    }
    
    /**
     * 记录推荐日志
     */
    private void logRecommendation(int readerId, BookRecommendation recommendation) {
        if (recommendation.getBook() == null) return;
        
        RecommendationLogDAO dao = new RecommendationLogDAO();
        if (!dao.exists(readerId, recommendation.getBook().getId(), recommendation.getRecommendType())) {
            RecommendationLog log = new RecommendationLog(
                readerId,
                recommendation.getBook().getId(),
                recommendation.getRecommendType(),
                recommendation.getScore(),
                recommendation.getReason()
            );
            dao.add(log);
        }
    }
    
    /**
     * 记录推荐点击
     */
    public void logClick(int readerId, int bookId, String recommendType) {
        recommendationLogDAO.incrementClickCount(readerId, bookId, recommendType);
    }
    
    /**
     * 记录推荐转化（借阅）
     */
    public void logConversion(int readerId, int bookId, String recommendType) {
        recommendationLogDAO.incrementBorrowCount(readerId, bookId, recommendType);
    }
    
    /**
     * 缓存类
     */
    private static class CachedRecommendation {
        private final List<BookRecommendation> recommendations;
        private final long createTime;
        
        public CachedRecommendation(List<BookRecommendation> recommendations) {
            this.recommendations = recommendations;
            this.createTime = System.currentTimeMillis();
        }
        
        public List<BookRecommendation> getRecommendations() {
            return recommendations;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - createTime > CACHE_EXPIRE_MS;
        }
    }
    
    /**
     * 清理过期缓存
     */
    public void clearExpiredCache() {
        recommendationCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
}
