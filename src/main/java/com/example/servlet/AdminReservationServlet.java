package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Book;
import com.example.bean.Notification;
import com.example.bean.Reservation;
import com.example.dao.BookDAO;
import com.example.dao.NotificationDAO;
import com.example.dao.ReservationDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 管理员端 - 预约管理Servlet
 * 提供预约列表、确认预约（设为ready）、取消预约等功能
 */
@WebServlet("/admin/reservation")
public class AdminReservationServlet extends HttpServlet {

    private ReservationDAO reservationDAO = new ReservationDAO();
    private BookDAO bookDAO = new BookDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String status = req.getParameter("status");
        List<Reservation> reservations;
        if (status != null && !status.isEmpty()) {
            // 按状态查询
            reservations = reservationDAO.listByStatus(status);
        } else {
            // 默认查所有
            reservations = reservationDAO.listAll();
        }
        req.setAttribute("reservations", reservations);
        req.setAttribute("currentStatus", status == null ? "all" : status);
        req.getRequestDispatcher("/admin_reservation.jsp").forward(req, resp);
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

        String action = req.getParameter("action");
        String reservationIdStr = req.getParameter("reservationId");
        String message = null;
        String error = null;

        if (reservationIdStr == null || reservationIdStr.isEmpty()) {
            error = "预约ID不能为空";
        } else {
            try {
                Integer reservationId = Integer.parseInt(reservationIdStr);
                Reservation reservation = reservationDAO.getById(reservationId);

                if (reservation == null) {
                    error = "预约记录不存在";
                } else if ("approve".equals(action)) {
                    // 确认预约：状态变为ready，不操作库存，通知读者
                    if (!"pending".equals(reservation.getStatus())) {
                        error = "只能确认待处理的预约";
                    } else {
                        boolean ok = reservationDAO.setReady(reservationId);
                        Book book = bookDAO.getById(reservation.getBookId());
                        if (ok && book != null) {
                            Notification n = new Notification();
                            n.setReaderId(reservation.getReaderId());
                            n.setType("reservation_ready");
                            n.setTitle("预约已确认");
                            n.setContent("您预约的《" + book.getTitle() + "》已确认可借阅，请尽快到【我的预约】中点击确认借阅完成借阅。");
                            n.setBookId(reservation.getBookId());
                            notificationDAO.add(n);
                            message = "预约已确认！已通知读者，等待读者确认借阅";
                        } else {
                            error = "确认预约失败";
                        }
                    }
                } else if ("reject".equals(action)) {
                    // 拒绝预约：状态变为cancelled
                    if (!"pending".equals(reservation.getStatus())) {
                        error = "只能拒绝待处理的预约";
                    } else {
                        boolean ok = reservationDAO.cancel(reservationId);
                        if (ok) {
                            Book book = bookDAO.getById(reservation.getBookId());
                            if (book != null) {
                                Notification n = new Notification();
                                n.setReaderId(reservation.getReaderId());
                                n.setType("reservation_rejected");
                                n.setTitle("预约拒绝通知");
                                n.setContent("抱歉，您预约的《" + book.getTitle() + "》已被拒绝。");
                                n.setBookId(reservation.getBookId());
                                notificationDAO.add(n);
                            }
                            message = "已拒绝预约";
                        } else {
                            error = "拒绝预约失败";
                        }
                    }
                } else if ("complete".equals(action)) {
                    // 完成预约：状态变为completed
                    boolean ok = reservationDAO.complete(reservationId);
                    if (ok) {
                        message = "预约已完成";
                    } else {
                        error = "操作失败";
                    }
                } else {
                    error = "未知操作";
                }
            } catch (NumberFormatException e) {
                error = "参数格式错误";
            } catch (Exception e) {
                e.printStackTrace();
                error = "系统异常: " + e.getMessage();
            }
        }

        if (message != null) req.setAttribute("message", message);
        if (error != null) req.setAttribute("error", error);

        // 重新加载列表
        List<Reservation> reservations = reservationDAO.listAll();
        req.setAttribute("reservations", reservations);
        req.getRequestDispatcher("/admin_reservation.jsp").forward(req, resp);
    }
}
