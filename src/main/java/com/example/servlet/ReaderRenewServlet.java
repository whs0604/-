package com.example.servlet;

import com.example.bean.Reader;
import com.example.bean.BorrowRecord;
import com.example.bean.Notification;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.NotificationDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/renew")
public class ReaderRenewServlet extends HttpServlet {
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String recordIdStr = req.getParameter("recordId");
        if (recordIdStr == null || recordIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/reader/home?error=参数错误");
            return;
        }
        try {
            Integer recordId = Integer.parseInt(recordIdStr);
            BorrowRecord record = borrowRecordDAO.getById(recordId);
            if (record == null || !record.getReaderId().equals(reader.getId()) || !"borrowed".equals(record.getStatus())) {
                resp.sendRedirect(req.getContextPath() + "/reader/home?error=无权操作或借阅记录不存在");
                return;
            }
            Integer renewCount = record.getRenewCount();
            if (renewCount != null && renewCount >= 2) {
                resp.sendRedirect(req.getContextPath() + "/reader/home?error=续借次数已达上限");
                return;
            }
            boolean ok = borrowRecordDAO.renewBorrowByReader(recordId);
            if (ok) {
                Notification n = new Notification();
                n.setReaderId(reader.getId());
                n.setType("renew_success");
                n.setTitle("续借成功通知");
                n.setContent("您已成功续借图书");
                n.setBookId(record.getBookId());
                notificationDAO.add(n);
            }
            resp.sendRedirect(req.getContextPath() + "/reader/home?msg=renew_success");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/reader/home?error=参数格式错误");
        }
    }
}
