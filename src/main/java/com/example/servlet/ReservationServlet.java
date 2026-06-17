package com.example.servlet;

import com.example.bean.Book;
import com.example.bean.BorrowRecord;
import com.example.bean.Notification;
import com.example.bean.Reader;
import com.example.bean.Reservation;
import com.example.dao.BookDAO;
import com.example.dao.BorrowRecordDAO;
import com.example.dao.NotificationDAO;
import com.example.dao.ReservationDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/reservation")
public class ReservationServlet extends HttpServlet {
    private ReservationDAO reservationDAO = new ReservationDAO();
    private BookDAO bookDAO = new BookDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        // GET方式支持预约操作（action=add）
        String action = req.getParameter("action");
        String bookIdStr = req.getParameter("bookId");
        String message = null;
        String error = null;

        if ("add".equals(action) && bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                Book book = bookDAO.getById(bookId);
                if (book != null) {
                    if (book.getStock() == null || book.getStock() <= 0) {
                        error = "库存不足，无法预约";
                    } else if (!"available".equals(book.getStatus())) {
                        error = "该图书当前不可预约";
                    } else if (reservationDAO.getWaitingByReaderAndBook(reader.getId(), bookId) != null) {
                        error = "您已预约过此书，请勿重复预约";
                    } else {
                        Reservation reservation = new Reservation();
                        reservation.setReaderId(reader.getId());
                        reservation.setBookId(bookId);
                        boolean ok = reservationDAO.add(reservation);
                        if (ok) {
                            Notification notification = new Notification();
                            notification.setReaderId(reader.getId());
                            notification.setType("reservation_waiting");
                            notification.setTitle("预约成功");
                            notification.setContent("您已预约《" + book.getTitle() + "》，等待管理员确认。确认后可在【我的预约】中点击确认借阅完成借阅。");
                            notification.setBookId(bookId);
                            notificationDAO.add(notification);
                            message = "预约成功！请等待管理员确认";
                        } else {
                            error = "预约失败，请稍后重试";
                        }
                    }
                }
            } catch (NumberFormatException e) { e.printStackTrace(); }
        }

        if (message != null) req.setAttribute("message", message);
        if (error != null) req.setAttribute("error", error);
        req.setAttribute("reservations", reservationDAO.listByReaderId(reader.getId()));
        req.getRequestDispatcher("/reader_reservation.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String action = req.getParameter("action");
        String bookIdStr = req.getParameter("bookId");
        String message = null;
        String error = null;

        if ("add".equals(action) && bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);
                Book book = bookDAO.getById(bookId);
                if (book != null) {
                    if (book.getStock() == null || book.getStock() <= 0) {
                        error = "库存不足，无法预约";
                    } else if (!"available".equals(book.getStatus())) {
                        error = "该图书当前不可预约";
                    } else if (reservationDAO.getWaitingByReaderAndBook(reader.getId(), bookId) != null) {
                        error = "您已预约过此书，请勿重复预约";
                    } else {
                        Reservation reservation = new Reservation();
                        reservation.setReaderId(reader.getId());
                        reservation.setBookId(bookId);
                        boolean ok = reservationDAO.add(reservation);
                        if (ok) {
                            Notification notification = new Notification();
                            notification.setReaderId(reader.getId());
                            notification.setType("reservation_waiting");
                            notification.setTitle("预约成功通知");
                            notification.setContent("您已预约《" + book.getTitle() + "》，图书到馆后管理员将确认并通知您");
                            notification.setBookId(bookId);
                            notificationDAO.add(notification);
                            message = "预约成功！请等待管理员确认";
                        } else {
                            error = "预约失败，请稍后重试";
                        }
                    }
                }
            } catch (NumberFormatException e) { e.printStackTrace(); }
        } else if ("cancel".equals(action)) {
            String reservationIdStr = req.getParameter("reservationId");
            if (reservationIdStr != null && !reservationIdStr.isEmpty()) {
                try {
                    Integer reservationId = Integer.parseInt(reservationIdStr);
                    reservationDAO.cancel(reservationId);
                    message = "已取消预约";
                } catch (NumberFormatException e) { e.printStackTrace(); }
            }
        } else if ("confirm_borrow".equals(action)) {
            // 读者确认借阅：从ready状态进入借阅流程
            String reservationIdStr = req.getParameter("reservationId");
            if (reservationIdStr != null && !reservationIdStr.isEmpty()) {
                try {
                    Integer reservationId = Integer.parseInt(reservationIdStr);
                    Reservation reservation = reservationDAO.getById(reservationId);
                    if (reservation == null) {
                        error = "预约记录不存在";
                    } else if (!reservation.getReaderId().equals(reader.getId())) {
                        error = "无权操作此预约";
                    } else if (!"confirmed".equals(reservation.getStatus())) {
                        error = "该预约尚未被管理员确认，无法借阅";
                    } else {
                        Book book = bookDAO.getById(reservation.getBookId());
                        if (book == null) {
                            error = "图书不存在";
                        } else if (book.getStock() == null || book.getStock() <= 0) {
                            error = "库存不足，无法借阅";
                        } else if (borrowRecordDAO.hasActiveBorrowOfBook(reader.getId(), reservation.getBookId())) {
                            error = "您已借阅此书且未归还，请先归还后再借阅";
                        } else {
                            // 检查借阅上限
                            int borrowCount = borrowRecordDAO.countBorrowingByReaderId(reader.getId());
                            if (borrowCount >= 5) {
                                error = "您已借阅5本图书，达到借阅上限";
                            } else {
                                // 1. 创建借阅记录（通过管理员确认的预约，允许借阅）
                                BorrowRecord record = new BorrowRecord();
                                record.setReaderId(reader.getId());
                                record.setBookId(reservation.getBookId());
                                boolean borrowOk = borrowRecordDAO.addWithExpected(record);
                                // 2. 扣减库存（仅当库存>0时扣减，确保不会出现负数）
                                boolean stockOk = true;
                                if (book.getStock() > 0) {
                                    stockOk = bookDAO.updateStock(reservation.getBookId(), -1);
                                }
                                // 3. 标记预约为已完成
                                boolean completeOk = reservationDAO.complete(reservationId);
                                if (borrowOk && stockOk && completeOk) {
                                    Notification n = new Notification();
                                    n.setReaderId(reader.getId());
                                    n.setType("borrow_success");
                                    n.setTitle("借阅成功");
                                    n.setContent("您通过预约成功借阅了《" + book.getTitle() + "》，请按时归还");
                                    n.setBookId(reservation.getBookId());
                                    notificationDAO.add(n);
                                    message = "借阅成功！请到读者中心查看借阅记录";
                                } else {
                                    error = "借阅失败，请稍后重试";
                                }
                            }
                        }
                        }
                } catch (NumberFormatException e) { e.printStackTrace(); }
            }
        }

        if (message != null) req.setAttribute("message", message);
        if (error != null) req.setAttribute("error", error);
        req.setAttribute("reservations", reservationDAO.listByReaderId(reader.getId()));
        req.getRequestDispatcher("/reader_reservation.jsp").forward(req, resp);
    }
}
