package com.example.servlet;

import com.example.bean.Book;
import com.example.bean.BookMetadata;
import com.example.service.ContentService;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 内容增强API接口
 */
@WebServlet("/api/content")
public class ContentServlet extends HttpServlet {
    private final ContentService service = new ContentService();
    private final Gson gson = new Gson();
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        
        String action = req.getParameter("action");
        String bookTitle = req.getParameter("bookTitle");
        String author = req.getParameter("author");
        
        if (bookTitle == null || bookTitle.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "请输入书名");
            resp.getWriter().write(gson.toJson(error));
            return;
        }
        
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            
            if ("summary".equals(action)) {
                // 生成摘要
                String summary = service.generateSummary(bookTitle);
                result.put("data", Map.of("summary", summary));
                
            } else if ("tags".equals(action)) {
                // 生成标签
                List<String> tags = service.generateTags(bookTitle, author);
                result.put("data", Map.of("tags", tags));
                
            } else if ("similar".equals(action)) {
                // 查找相似图书
                List<Book> similarBooks = service.findSimilarBooks(bookTitle);
                result.put("data", Map.of("similarBooks", similarBooks));
                
            } else if ("metadata".equals(action)) {
                // 生成完整元数据
                BookMetadata metadata = service.enhanceBookMetadata(bookTitle);
                result.put("data", metadata);
                
            } else {
                // 默认生成摘要
                String summary = service.generateSummary(bookTitle);
                result.put("data", Map.of("summary", summary));
            }
            
            resp.getWriter().write(gson.toJson(result));
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "内容增强服务暂时不可用，请稍后再试");
            resp.getWriter().write(gson.toJson(error));
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        
        String action = req.getParameter("action");
        String bookTitle = req.getParameter("bookTitle");
        String author = req.getParameter("author");
        
        if (bookTitle == null || bookTitle.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "请输入书名");
            resp.getWriter().write(gson.toJson(error));
            return;
        }
        
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            
            if ("tags".equals(action)) {
                List<String> tags = service.generateTags(bookTitle, author);
                result.put("data", Map.of("tags", tags));
            } else {
                String summary = service.generateSummary(bookTitle);
                result.put("data", Map.of("summary", summary));
            }
            
            resp.getWriter().write(gson.toJson(result));
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "服务暂时不可用");
            resp.getWriter().write(gson.toJson(error));
        }
    }
}
