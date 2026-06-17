package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Book;
import com.example.bean.BorrowRecord;
import com.example.bean.Reader;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.ReaderDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 功能4: 图书借阅功能
 * - 图书库存数量验证（库存为0不可借阅）
 * - 同一读者借阅上限验证（最多借5本）
 */
@WebServlet("/borrow")
public class BorrowServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();
    private ReaderDAO readerDAO = new ReaderDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 功能1: 获取Session验证登录状态（支持管理员和读者）
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        if (admin == null && reader == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 功能4: 获取要借阅的图书ID
        String bookIdStr = req.getParameter("bookId");
        if (bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                Book book = bookDAO.getById(bookId);
                req.setAttribute("book", book);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        // 功能4: 转发到借阅页面
        req.getRequestDispatcher("/borrow.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 功能1: 设置请求编码，防止中文乱码
        req.setCharacterEncoding("UTF-8");
        
        // 功能1: 获取Session验证登录状态（支持管理员和读者）
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        if (admin == null && reader == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 功能4: 获取读者编号（管理员代借需要；读者自助借阅可空）
        String readerNo = req.getParameter("readerNo");
        // 功能4: 获取图书ID
        String bookIdStr = req.getParameter("bookId");

        String error = null;

        // 如果是读者自助借阅，使用session中的reader；否则使用表单中的readerNo
        Reader targetReader = null;
        if (reader != null) {
            // 读者自助借阅
            targetReader = reader;
        } else if (readerNo != null && !readerNo.trim().isEmpty()) {
            // 管理员代为借阅
            targetReader = readerDAO.getByReaderNo(readerNo.trim());
            if (targetReader == null) {
                error = "读者不存在";
            }
        } else {
            error = "读者编号不能为空";
        }

        // 功能4: 参数验证
        if (error == null && bookIdStr == null || bookIdStr.isEmpty()) {
            error = "图书ID不能为空";
        } else if (error == null) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                // 功能4: 根据读者编号查询读者信息
                final Reader finalReader = targetReader;

                if (finalReader == null) {
                    error = "读者不存在";
                } else {
                    // 功能4: 获取图书信息
                    Book book = bookDAO.getById(bookId);
                    if (book == null) {
                        error = "图书不存在";
                    } else if (book.getStock() <= 0) {
                        // 功能4: 图书库存数量验证（库存为0不可借阅）
                        error = "图书库存不足，无法借阅";
                    } else if (!"available".equals(book.getStatus())) {
                        error = "图书状态不可借阅";
                    } else {
                        // 功能4: 同一读者借阅上限验证（最多借5本）
                        int borrowingCount = borrowRecordDAO.countBorrowingByReaderId(finalReader.getId());
                        if (borrowingCount >= 5) {
                            // 功能4: 该读者已借阅5本图书，达到借阅上限
                            error = "该读者已借阅5本图书，达到借阅上限";
                        } else {
                            // 功能4: 检查是否存在已归还的记录（可续借）
                            BorrowRecord returnedRecord = borrowRecordDAO.getReturnedRecord(finalReader.getId(), bookId);
                            
                            boolean borrowSuccess;
                            int currentAdminId = admin != null ? admin.getId() : 1; // 读者自助借阅时使用默认管理员
                            if (returnedRecord != null) {
                                // 功能4: 更新已归还的记录，重新借阅
                                borrowSuccess = borrowRecordDAO.renewBorrow(returnedRecord.getId(), currentAdminId);
                            } else {
                                // 功能4: 创建新的借阅记录
                                BorrowRecord record = new BorrowRecord();
                                record.setReaderId(finalReader.getId());
                                record.setBookId(bookId);
                                record.setAdminId(currentAdminId);
                                borrowSuccess = borrowRecordDAO.add(record);
                            }
                            
                            // 功能4: 扣减库存
                            if (borrowSuccess && bookDAO.updateStock(bookId, -1)) {
                                req.setAttribute("success", "借阅成功！");
                            } else {
                                error = "借阅失败，请稍后重试";
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                error = "参数格式错误";
            }
        }

        if (error != null) {
            req.setAttribute("error", error);
        }

        // 功能4: 重新获取图书信息用于页面展示
        if (bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                Book book = bookDAO.getById(bookId);
                req.setAttribute("book", book);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        req.getRequestDispatcher("/borrow.jsp").forward(req, resp);
    }
}
