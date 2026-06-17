package com.example.servlet;

import com.example.bean.Admin;
import com.example.service.AdminQAService;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/admin/ai")
public class AdminAIServlet extends HttpServlet {
    
    private final AdminQAService adminQAService = new AdminQAService();
    private final Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher("/ai_assistant.jsp").forward(req, resp);
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        
        if (admin == null) {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "请先登录")));
            return;
        }
        
        String question = req.getParameter("question");
        
        if (question == null || question.trim().isEmpty()) {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "请输入问题")));
            return;
        }
        
        try {
            String answer = adminQAService.answerAdminQuestion(question);
            resp.getWriter().write(gson.toJson(Map.of("success", true, "answer", answer)));
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "回答失败")));
        }
    }
}
