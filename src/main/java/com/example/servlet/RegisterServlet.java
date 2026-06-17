package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Reader;
import com.example.dao.AdminDAO;
import com.example.dao.ReaderDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private AdminDAO adminDAO = new AdminDAO();
    private ReaderDAO readerDAO = new ReaderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        String type = req.getParameter("type");
        String error = null;
        String success = null;

        if ("admin".equals(type)) {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String confirmPassword = req.getParameter("confirmPassword");
            String realName = req.getParameter("realName");

            if (username == null || username.trim().isEmpty()) {
                error = "用户名不能为空";
            } else if (password == null || password.trim().isEmpty()) {
                error = "密码不能为空";
            } else if (!password.equals(confirmPassword)) {
                error = "两次输入的密码不一致";
            } else if (realName == null || realName.trim().isEmpty()) {
                error = "真实姓名不能为空";
            } else if (adminDAO.existsUsername(username)) {
                error = "用户名已存在";
            } else {
                Admin admin = new Admin();
                admin.setUsername(username.trim());
                admin.setPassword(password);
                admin.setRealName(realName.trim());
                
                if (adminDAO.add(admin)) {
                    success = "管理员注册成功！请登录";
                } else {
                    error = "注册失败，请稍后重试";
                }
            }
        } else if ("reader".equals(type)) {
            String readerNo = req.getParameter("readerNo");
            String password = req.getParameter("password");
            String confirmPassword = req.getParameter("confirmPassword");
            String name = req.getParameter("name");
            String gender = req.getParameter("gender");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");

            if (readerNo == null || readerNo.trim().isEmpty()) {
                error = "读者编号不能为空";
            } else if (password == null || password.trim().isEmpty()) {
                error = "密码不能为空";
            } else if (!password.equals(confirmPassword)) {
                error = "两次输入的密码不一致";
            } else if (name == null || name.trim().isEmpty()) {
                error = "姓名不能为空";
            } else if (readerDAO.existsReaderNo(readerNo)) {
                error = "读者编号已存在";
            } else {
                Reader reader = new Reader();
                reader.setReaderNo(readerNo.trim());
                reader.setPassword(password);
                reader.setName(name.trim());
                reader.setGender(gender != null ? gender : "other");
                reader.setPhone(phone);
                reader.setEmail(email);
                reader.setStatus("active");
                
                if (readerDAO.add(reader)) {
                    success = "读者注册成功！请登录";
                } else {
                    error = "注册失败，请稍后重试";
                }
            }
        } else {
            error = "请选择注册类型";
        }

        if (error != null) {
            req.setAttribute("error", error);
        }
        if (success != null) {
            req.setAttribute("success", success);
        }
        req.setAttribute("type", type);
        
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }
}