package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Reader;
import com.example.service.QAService;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/qa")
public class QAServlet extends HttpServlet {
    private final QAService service = new QAService();
    private final Gson gson = new Gson();
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        
        if (admin == null && reader == null) {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "请先登录")));
            return;
        }
        
        String question = req.getParameter("question");
        String type = req.getParameter("type");
        
        if (question == null || question.trim().isEmpty()) {
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "请输入问题")));
            return;
        }
        
        try {
            String answer;
            if ("library".equals(type)) {
                answer = service.answerLibraryQuestion(question);
            } else if ("book".equals(type)) {
                answer = service.searchBookInfo(question);
            } else {
                answer = service.generalConsultation(question);
            }
            
            resp.getWriter().write(gson.toJson(Map.of("success", true, "answer", answer)));
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write(gson.toJson(Map.of("success", false, "message", "回答失败")));
        }
    }
}