package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Book;
import com.example.bean.Reader;
import com.example.dao.BookDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/book/detail")
public class BookDetailServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 验证登录状态（支持管理员和读者）
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        if (admin == null && reader == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 获取图书ID
        String bookIdStr = req.getParameter("id");
        if (bookIdStr == null || bookIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
            return;
        }

        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            Book book = bookDAO.getById(bookId);
            
            if (book == null) {
                resp.sendRedirect(req.getContextPath() + "/book/list");
                return;
            }

            req.setAttribute("book", book);
            req.getRequestDispatcher("/book_detail.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }
    }
}