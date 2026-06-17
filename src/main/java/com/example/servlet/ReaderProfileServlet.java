package com.example.servlet;

import com.example.bean.Reader;
import com.example.dao.ReaderDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/profile")
public class ReaderProfileServlet extends HttpServlet {

    private ReaderDAO readerDAO = new ReaderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        Reader latest = readerDAO.getById(reader.getId());
        req.setAttribute("reader", latest);
        req.getRequestDispatcher("/reader_profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        String action = req.getParameter("action");

        if ("update".equals(action)) {
            String name = req.getParameter("name");
            String gender = req.getParameter("gender");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");
            Reader updated = readerDAO.getById(reader.getId());
            updated.setName(name);
            updated.setGender(gender);
            updated.setPhone(phone);
            updated.setEmail(email);
            readerDAO.update(updated);
            session.setAttribute("reader", updated);
            req.setAttribute("success", "个人资料更新成功！");
        } else if ("password".equals(action)) {
            String oldPwd = req.getParameter("oldPassword");
            String newPwd = req.getParameter("newPassword");
            String confirmPwd = req.getParameter("confirmPassword");

            Reader current = readerDAO.getById(reader.getId());
            if (current.getPassword() == null || !current.getPassword().equals(oldPwd)) {
                req.setAttribute("error", "原密码错误");
            } else if (newPwd == null || newPwd.length() < 4) {
                req.setAttribute("error", "新密码长度不足");
            } else if (!newPwd.equals(confirmPwd)) {
                req.setAttribute("error", "两次输入的新密码不一致");
            } else {
                current.setPassword(newPwd);
                readerDAO.update(current);
                session.setAttribute("reader", current);
                req.setAttribute("success", "密码修改成功！");
            }
        }

        Reader latest = readerDAO.getById(reader.getId());
        req.setAttribute("reader", latest);
        req.getRequestDispatcher("/reader_profile.jsp").forward(req, resp);
    }
}
