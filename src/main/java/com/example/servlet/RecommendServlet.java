package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.BookRecommendation;
import com.example.bean.Reader;
import com.example.service.RecommendationService;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能推荐API接口
 */
@WebServlet("/api/recommend")
public class RecommendServlet extends HttpServlet {
    private final RecommendationService service = new RecommendationService();
    private final Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        
        // 未登录用户可以访问API（前端已处理登录状态）
        
        String type = req.getParameter("type");
        String query = req.getParameter("query");
        
        try {
            List<BookRecommendation> recommendations;
            
            if ("reader".equals(type)) {
                int readerId = reader != null ? reader.getId() : 1;
                recommendations = service.recommendByReaderIdWithReason(readerId);
            } else if ("book".equals(type) && query != null && !query.isEmpty()) {
                recommendations = service.recommendByBookWithReason(query);
            } else if ("scenario".equals(type) && query != null && !query.isEmpty()) {
                recommendations = service.recommendByScenarioWithReason(query);
            } else if ("hot".equals(type)) {
                int limit = parseInt(req.getParameter("limit"), 5);
                recommendations = service.recommendHot(limit);
            } else if ("new".equals(type)) {
                int limit = parseInt(req.getParameter("limit"), 5);
                recommendations = service.recommendNew(limit);
            } else if ("random".equals(type)) {
                int limit = parseInt(req.getParameter("limit"), 5);
                recommendations = service.recommendRandom(limit);
            } else {
                // 默认基于读者的推荐
                int readerId = reader != null ? reader.getId() : 1;
                recommendations = service.recommendByReaderIdWithReason(readerId);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", recommendations);
            result.put("count", recommendations.size());
            
            resp.getWriter().write(gson.toJson(result));
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "推荐服务暂时不可用，请稍后再试");
            resp.getWriter().write(gson.toJson(error));
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
    
    /**
     * 记录推荐点击
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        
        if (reader == null) {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "请先登录")));
            return;
        }
        
        String action = req.getParameter("action");
        
        if ("click".equals(action)) {
            int bookId = parseInt(req.getParameter("bookId"), 0);
            String recommendType = req.getParameter("recommendType");
            
            if (bookId > 0 && recommendType != null) {
                service.logClick(reader.getId(), bookId, recommendType);
                resp.getWriter().write(gson.toJson(Map.of("success", true)));
            } else {
                resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "参数错误")));
            }
        } else if ("convert".equals(action)) {
            int bookId = parseInt(req.getParameter("bookId"), 0);
            String recommendType = req.getParameter("recommendType");
            
            if (bookId > 0 && recommendType != null) {
                service.logConversion(reader.getId(), bookId, recommendType);
                resp.getWriter().write(gson.toJson(Map.of("success", true)));
            } else {
                resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "参数错误")));
            }
        } else {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "未知操作")));
        }
    }
    
    /**
     * 解析整数，带默认值
     */
    private int parseInt(String value, int defaultValue) {
        try {
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
