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
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 功能1: 管理员登录功能
 * - 用户名密码非空验证
 * - Session登录状态保持
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private AdminDAO adminDAO = new AdminDAO();
    private ReaderDAO readerDAO = new ReaderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 功能1: 转发到登录页面
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 功能1: 设置请求编码，防止中文乱码
        req.setCharacterEncoding("UTF-8");
        
        // 功能1: 获取登录参数（用户类型：管理员或读者）
        String type = req.getParameter("type");
        // 功能1: 获取用户名/读者编号
        String username = req.getParameter("username");
        // 功能1: 获取密码
        String password = req.getParameter("password");

        // 功能1: 用户名非空验证
        if (username == null || username.trim().isEmpty()) {
            req.setAttribute("error", "用户名不能为空");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        // 功能1: 密码非空验证
        if (password == null || password.trim().isEmpty()) {
            req.setAttribute("error", "密码不能为空");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        // 功能1: 创建Session，用于登录状态保持
        HttpSession session = req.getSession();
        
        // 功能1: 判断登录类型
        if ("reader".equals(type)) {
            // 功能1: 读者登录验证
            Reader reader = readerDAO.login(username, password);
            if (reader != null) {
                // 功能1: 保存读者登录信息到Session
                session.setAttribute("reader", reader);
                // 功能1: 清除可能存在的管理员登录信息
                session.removeAttribute("admin");
                // 功能1: 登录成功，重定向到读者首页
                resp.sendRedirect(req.getContextPath() + "/reader/home");
            } else {
                // 功能1: 登录失败，返回错误信息
                req.setAttribute("error", "读者编号或密码错误");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        } else {
            // 功能1: 管理员登录验证
            Admin admin = adminDAO.login(username, password);
            if (admin != null) {
                // 功能1: 保存管理员登录信息到Session
                session.setAttribute("admin", admin);
                // 功能1: 清除可能存在的读者登录信息
                session.removeAttribute("reader");
                // 功能1: 登录成功，重定向到图书列表页
                resp.sendRedirect(req.getContextPath() + "/book/list");
            } else {
                // 功能1: 登录失败，返回错误信息
                req.setAttribute("error", "用户名或密码错误");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        }
    }
}
