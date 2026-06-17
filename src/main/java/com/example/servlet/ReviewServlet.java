package com.example.servlet;

import com.example.bean.Reader;
import com.example.bean.Book;
import com.example.bean.BookReview;
import com.example.dao.BookDAO;
import com.example.dao.BookReviewDAO;
import com.example.dao.BorrowRecordDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/review")
public class ReviewServlet extends HttpServlet {

    private BookReviewDAO reviewDAO = new BookReviewDAO();
    private BookDAO bookDAO = new BookDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setAttribute("reviews", reviewDAO.listByReaderId(reader.getId()));
        req.getRequestDispatcher("/reader_review.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        String action = req.getParameter("action");
        String bookIdStr = req.getParameter("bookId");

        if (bookIdStr != null && !bookIdStr.isEmpty()) {
            try {
                Integer bookId = Integer.parseInt(bookIdStr);

                if ("add".equals(action) || "update".equals(action)) {
                    String ratingStr = req.getParameter("rating");
                    String comment = req.getParameter("comment");
                    if (ratingStr == null || ratingStr.isEmpty()) {
                        resp.sendRedirect(req.getContextPath() + "/book/detail?id=" + bookId);
                        return;
                    }
                    Integer rating = Integer.parseInt(ratingStr);
                    if (rating < 1) rating = 1;
                    if (rating > 5) rating = 5;

                    BookReview existing = reviewDAO.getByReaderAndBook(reader.getId(), bookId);
                    if (existing != null) {
                        existing.setRating(rating);
                        existing.setComment(comment);
                        reviewDAO.update(existing);
                    } else {
                        if (!borrowRecordDAO.hasActiveBorrowOfBook(reader.getId(), bookId)) {
                            boolean hasBorrowed = borrowRecordDAO.listByReaderId(reader.getId()).stream()
                                .anyMatch(r -> bookId.equals(r.getBookId()));
                            if (!hasBorrowed) {
                                resp.sendRedirect(req.getContextPath() + "/book/detail?id=" + bookId);
                                return;
                            }
                        }
                        BookReview review = new BookReview();
                        review.setReaderId(reader.getId());
                        review.setBookId(bookId);
                        review.setRating(rating);
                        review.setComment(comment);
                        reviewDAO.add(review);
                    }
                } else if ("delete".equals(action)) {
                    String idStr = req.getParameter("id");
                    if (idStr != null && !idStr.isEmpty()) {
                        reviewDAO.delete(Integer.parseInt(idStr));
                    }
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        String referer = req.getHeader("Referer");
        if (referer != null && referer.contains("/book/detail")) {
            resp.sendRedirect(referer);
        } else {
            resp.sendRedirect(req.getContextPath() + "/reader/review");
        }
    }
}
