package com.example.servlet;

import com.example.bean.Reader;
import com.example.bean.Book;
import com.example.bean.BorrowRecord;
import com.example.bean.Notification;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.NotificationDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/borrow")
public class ReaderBorrowServlet extends HttpServlet {
    private BookDAO bookDAO = new BookDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String bookIdStr = req.getParameter("bookId");
        if (bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                Book book = bookDAO.getById(bookId);
                req.setAttribute("book", book);
            } catch (NumberFormatException e) { e.printStackTrace(); }
        }
        req.getRequestDispatcher("/book_detail.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        // 读者端统一走预约流程，不直接借阅
        String bookIdStr = req.getParameter("bookId");
        if (bookIdStr != null && !bookIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/reader/reservation?action=add&bookId=" + bookIdStr);
        } else {
            resp.sendRedirect(req.getContextPath() + "/reader/reservation");
        }
    }
}
