package com.example.servlet;

import com.example.bean.Reader;
import com.example.bean.BorrowRecord;
import com.example.dao.BorrowRecordDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/reader/home")
public class ReaderHomeServlet extends HttpServlet {

    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        
        if (reader == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<BorrowRecord> records = borrowRecordDAO.listByReaderId(reader.getId());
        req.setAttribute("records", records);
        
        req.getRequestDispatcher("/reader_home.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
