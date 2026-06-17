package com.example.service;

import com.example.ai.AIClient;
import com.example.bean.Book;
import com.example.bean.BookMetadata;
import com.example.dao.BookDAO;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内容增强服务优化版
 * 支持缓存、标签规范化、元数据增强
 */
public class ContentService {
    private final AIClient aiClient;
    private final BookDAO bookDAO;
    
    // 缓存
    private final Map<String, String> summaryCache = new ConcurrentHashMap<>();
    private final Map<String, List<String>> tagsCache = new ConcurrentHashMap<>();
    private final Map<String, BookMetadata> metadataCache = new ConcurrentHashMap<>();
    private static final long CACHE_EXPIRE_MS = 60 * 60 * 1000; // 1小时过期
    
    // 预设标签词库（用于规范化）
    private static final Set<String> VALID_TAGS = new HashSet<>(Arrays.asList(
        "编程", "Java", "Python", "数据库", "SQL", "MySQL", "Oracle",
        "算法", "数据结构", "前端", "HTML", "CSS", "JavaScript", "Vue", "React",
        "后端", "Spring", "SpringBoot", "Servlet", "JSP",
        "架构", "微服务", "Docker", "Kubernetes", "云原生",
        "机器学习", "深度学习", "人工智能", "AI", "神经网络",
        "入门", "进阶", "高级", "实战", "基础", "原理", "源码"
    ));
    
    // 标签映射（规范化）
    private static final Map<String, String> TAG_MAPPINGS = new HashMap<>();
    static {
        TAG_MAPPINGS.put("java", "Java");
        TAG_MAPPINGS.put("python", "Python");
        TAG_MAPPINGS.put("javascript", "JavaScript");
        TAG_MAPPINGS.put("js", "JavaScript");
        TAG_MAPPINGS.put("html5", "HTML");
        TAG_MAPPINGS.put("css3", "CSS");
        TAG_MAPPINGS.put("入门级", "入门");
        TAG_MAPPINGS.put("零基础", "入门");
        TAG_MAPPINGS.put("初学者", "入门");
        TAG_MAPPINGS.put("进阶", "进阶");
        TAG_MAPPINGS.put("高级", "高级");
        TAG_MAPPINGS.put("machine learning", "机器学习");
        TAG_MAPPINGS.put("deep learning", "深度学习");
        TAG_MAPPINGS.put("artificial intelligence", "人工智能");
    }
    
    public ContentService() {
        this.aiClient = new AIClient();
        this.bookDAO = new BookDAO();
    }
    
    /**
     * 生成图书摘要（带缓存）
     */
    public String generateSummary(String bookTitle) {
        String cacheKey = "summary:" + bookTitle;
        
        // 缓存命中
        if (summaryCache.containsKey(cacheKey)) {
            return summaryCache.get(cacheKey);
        }
        
        // 检查数据库是否有缓存的摘要
        Book book = bookDAO.search(bookTitle, 1, 1).stream().findFirst().orElse(null);
        if (book != null && book.getSummary() != null && !book.getSummary().isEmpty()) {
            summaryCache.put(cacheKey, book.getSummary());
            return book.getSummary();
        }
        
        String prompt = String.format(
            "请为《%s》这本书生成内容摘要和核心知识点。\n\n" +
            "要求：\n" +
            "1. 内容摘要（约150字），简明扼要\n" +
            "2. 核心知识点（3-5条），每条简短\n" +
            "3. 适合人群\n" +
            "4. 使用中文回答\n", bookTitle);
        
        try {
            String summary = aiClient.chat(prompt);
            
            // 缓存结果
            summaryCache.put(cacheKey, summary);
            
            // 如果找到了图书，保存到数据库
            if (book != null) {
                bookDAO.updateSummary(book.getId(), summary);
            }
            
            return summary;
        } catch (IOException e) {
            e.printStackTrace();
            return "无法生成摘要，请稍后重试。";
        }
    }
    
    /**
     * 生成图书标签（带规范化）
     */
    public List<String> generateTags(String bookTitle, String author) {
        String cacheKey = "tags:" + bookTitle + "|" + (author != null ? author : "");
        
        // 缓存命中
        if (tagsCache.containsKey(cacheKey)) {
            return tagsCache.get(cacheKey);
        }
        
        String prompt = String.format(
            "为《%s》(作者：%s)生成分类标签。\n\n" +
            "要求：\n" +
            "1. 生成5-8个分类标签\n" +
            "2. 涵盖：主题领域、难度级别、技术栈\n" +
            "3. 标签简短（2-4个字），用逗号分隔\n" +
            "4. 只输出标签，不要其他解释\n" +
            "例如输出：Java, 编程, 入门, Spring, 后端\n",
            bookTitle, author != null ? author : "未知");
        
        try {
            String response = aiClient.chat(prompt);
            List<String> tags = parseAndNormalizeTags(response);
            
            // 缓存结果
            tagsCache.put(cacheKey, tags);
            
            return tags;
        } catch (IOException e) {
            e.printStackTrace();
            return Arrays.asList("未分类");
        }
    }
    
    /**
     * 解析并规范化标签
     */
    private List<String> parseAndNormalizeTags(String response) {
        Set<String> uniqueTags = new LinkedHashSet<>();
        
        // 按多种分隔符分割
        String[] parts = response.split("[,，、\\n\\r]");
        for (String part : parts) {
            String tag = part.trim()
                .replaceAll("[《》\"''『』【】\\[\\]（）()]", "")
                .replaceAll("^[\\d.、·]+", "")
                .replaceAll("^\\*+", "")
                .trim();
            
            if (tag.isEmpty() || tag.length() > 8) continue;
            if (tag.matches(".*推荐|.*简介|.*说明|.*提示")) continue;
            
            // 规范化标签
            String normalized = normalizeTag(tag);
            if (!normalized.isEmpty()) {
                uniqueTags.add(normalized);
            }
        }
        
        // 返回最多8个标签
        List<String> result = new ArrayList<>(uniqueTags);
        if (result.size() > 8) {
            return result.subList(0, 8);
        }
        
        return result;
    }
    
    /**
     * 规范化单个标签
     */
    private String normalizeTag(String tag) {
        if (tag == null || tag.isEmpty()) return "";
        
        // 转为小写进行匹配
        String lower = tag.toLowerCase();
        
        // 检查映射表
        if (TAG_MAPPINGS.containsKey(lower)) {
            return TAG_MAPPINGS.get(lower);
        }
        
        // 检查是否在预设标签库中
        for (String validTag : VALID_TAGS) {
            if (lower.contains(validTag.toLowerCase())) {
                return validTag;
            }
        }
        
        // 如果长度合适，直接返回
        if (tag.length() >= 2 && tag.length() <= 6) {
            return tag;
        }
        
        return "";
    }
    
    /**
     * 查找相似图书
     */
    public List<Book> findSimilarBooks(String bookTitle) {
        String cacheKey = "similar:" + bookTitle;
        
        // 简单的内存缓存
        if (metadataCache.containsKey(cacheKey)) {
            BookMetadata cached = metadataCache.get(cacheKey);
            return cached != null ? Collections.singletonList(cached.getBook()) : new ArrayList<>();
        }
        
        Book book = bookDAO.search(bookTitle, 1, 1).stream().findFirst().orElse(null);
        
        String prompt = String.format(
            "请找出与《%s》相似或可能重复的书籍名称。\n\n" +
            "要求：\n" +
            "1. 考虑书名的不同表述方式\n" +
            "2. 包括中英文版本\n" +
            "3. 包括同系列书籍\n" +
            "4. 只返回书名列表，每行一个\n" +
            "5. 不需要解释说明\n",
            bookTitle);
        
        try {
            String response = aiClient.chat(prompt);
            List<String> names = parseNames(response);
            List<Book> similarBooks = searchBooksByName(names);
            
            // 缓存结果
            if (book != null && !similarBooks.isEmpty()) {
                BookMetadata metadata = new BookMetadata(book);
                metadataCache.put(cacheKey, metadata);
            }
            
            return similarBooks;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * 生成完整的图书元数据
     */
    public BookMetadata enhanceBookMetadata(String bookTitle) {
        String cacheKey = "metadata:" + bookTitle;
        
        // 缓存命中
        if (metadataCache.containsKey(cacheKey)) {
            return metadataCache.get(cacheKey);
        }
        
        Book book = bookDAO.search(bookTitle, 1, 1).stream().findFirst().orElse(null);
        
        String prompt = String.format(
            "请分析图书《%s》，生成以下信息：\n\n" +
            "1. 一句话简介（不超过50字）\n" +
            "2. 核心价值点（3条，每条不超过30字）\n" +
            "3. 适合人群（不超过30字）\n" +
            "4. 阅读建议（不超过50字）\n\n" +
            "使用以下JSON格式返回：\n" +
            "{\"summary\":\"...\", \"keyPoints\":[\"...\",\"...\",\"...\"], \"targetAudience\":\"...\", \"readingTips\":\"...\"}\n",
            bookTitle);
        
        try {
            String response = aiClient.chat(prompt);
            BookMetadata metadata = parseMetadata(response, book);
            
            // 缓存结果
            metadataCache.put(cacheKey, metadata);
            
            // 如果有图书，更新数据库中的摘要
            if (book != null && metadata.getSummary() != null) {
                bookDAO.updateSummary(book.getId(), metadata.getSummary());
            }
            
            return metadata;
        } catch (IOException e) {
            e.printStackTrace();
            return book != null ? new BookMetadata(book) : new BookMetadata();
        }
    }
    
    /**
     * 解析元数据JSON响应
     */
    private BookMetadata parseMetadata(String response, Book book) {
        BookMetadata metadata = new BookMetadata(book);
        
        try {
            // 简单解析JSON
            String summary = extractJsonValue(response, "summary");
            metadata.setSummary(summary);
            
            // 解析关键点
            List<String> keyPoints = new ArrayList<>();
            if (response.contains("\"keyPoints\"")) {
                String keyPointsStr = extractJsonArray(response, "keyPoints");
                if (keyPointsStr != null) {
                    String[] points = keyPointsStr.split("[,，]");
                    for (String point : points) {
                        point = point.trim().replaceAll("^\"|\"$", "").trim();
                        if (!point.isEmpty() && point.length() <= 30) {
                            keyPoints.add(point);
                        }
                    }
                }
            }
            metadata.setKeyPoints(keyPoints);
            
            String audience = extractJsonValue(response, "targetAudience");
            metadata.setTargetAudience(audience);
            
            String tips = extractJsonValue(response, "readingTips");
            metadata.setReadingTips(tips);
            
        } catch (Exception e) {
            // 解析失败，使用默认处理
            metadata.setSummary(response);
        }
        
        return metadata;
    }
    
    /**
     * 提取JSON值
     */
    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }
    
    /**
     * 提取JSON数组
     */
    private String extractJsonArray(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\\[([^\\]]+)\\]";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }
    
    /**
     * 解析书名列表
     */
    private List<String> parseNames(String response) {
        List<String> names = new ArrayList<>();
        String[] lines = response.split("\n");
        for (String line : lines) {
            String trimmed = line.trim()
                .replaceAll("^[\\d.、·]+", "")
                .replaceAll("^[《\"']+", "")
                .replaceAll("[》\"']+$", "");
            
            if (!trimmed.isEmpty() && trimmed.length() <= 100 
                && !trimmed.matches(".*解释|.*说明|.*抱歉|.*没有.*")) {
                names.add(trimmed);
            }
        }
        return names;
    }
    
    /**
     * 根据书名搜索图书
     */
    private List<Book> searchBooksByName(List<String> bookNames) {
        List<Book> result = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();
        
        for (String name : bookNames) {
            if (result.size() >= 5) break;
            
            List<Book> books = bookDAO.search(name, 1, 1);
            for (Book book : books) {
                if (!addedIds.contains(book.getId())) {
                    result.add(book);
                    addedIds.add(book.getId());
                }
            }
        }
        
        return result;
    }
    
    /**
     * 清理过期缓存
     */
    public void clearExpiredCache() {
        // 简单实现，实际应该记录缓存时间
        if (summaryCache.size() > 100) {
            summaryCache.clear();
        }
        if (tagsCache.size() > 100) {
            tagsCache.clear();
        }
        if (metadataCache.size() > 100) {
            metadataCache.clear();
        }
    }
    
    /**
     * 获取缓存统计信息
     */
    public Map<String, Integer> getCacheStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("summaryCache", summaryCache.size());
        stats.put("tagsCache", tagsCache.size());
        stats.put("metadataCache", metadataCache.size());
        return stats;
    }
}
