package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.BorrowRecord;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 还书功能: 图书归还功能
 * - 查看所有借阅记录
 * - 执行还书操作
 * - 自动增加图书库存
 */
@WebServlet({"/borrow/records", "/borrow/return"})
public class BorrowRecordServlet extends HttpServlet {

    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");

        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String uri = req.getRequestURI();

        if (uri.endsWith("/return")) {
            // 还书功能: 获取还书记录详情
            String recordIdStr = req.getParameter("recordId");
            if (recordIdStr != null && !recordIdStr.isEmpty()) {
                try {
                    Integer recordId = Integer.parseInt(recordIdStr);
                    BorrowRecord record = borrowRecordDAO.getById(recordId);
                    req.setAttribute("record", record);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            req.getRequestDispatcher("/borrow_return.jsp").forward(req, resp);
        } else {
            // 还书功能: 获取所有借阅记录列表
            List<BorrowRecord> records = borrowRecordDAO.listAll();
            req.setAttribute("records", records);
            req.getRequestDispatcher("/borrow_records.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");

        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String uri = req.getRequestURI();

        if (uri.endsWith("/return")) {
            // 还书功能: 处理还书请求
            String recordIdStr = req.getParameter("recordId");
            String error = null;
            String success = null;

            if (recordIdStr == null || recordIdStr.isEmpty()) {
                error = "参数错误";
            } else {
                try {
                    Integer recordId = Integer.parseInt(recordIdStr);
                    BorrowRecord record = borrowRecordDAO.getById(recordId);

                    if (record == null) {
                        error = "借阅记录不存在";
                    } else if (!"borrowed".equals(record.getStatus())) {
                        error = "该图书已归还";
                    } else {
                        // 还书功能: 执行还书操作
                        if (borrowRecordDAO.returnBook(recordId)) {
                            // 还书功能: 自动增加图书库存
                            bookDAO.updateStock(record.getBookId(), 1);
                            success = "还书成功！";
                        } else {
                            error = "还书失败，请重试";
                        }
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                    error = "参数格式错误";
                }
            }

            if (error != null) {
                req.setAttribute("error", error);
            }
            if (success != null) {
                req.setAttribute("success", success);
            }

            // 还书功能: 重新获取记录列表
            List<BorrowRecord> records = borrowRecordDAO.listAll();
            req.setAttribute("records", records);
            req.getRequestDispatcher("/borrow_records.jsp").forward(req, resp);
        }
    }
}
