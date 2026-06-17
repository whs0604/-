package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Book;
import com.example.dao.BookDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;

@WebServlet("/book/manage")
public class BookManageServlet extends HttpServlet {
    private BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String error = null;

        if ("add".equals(action)) {
            req.getRequestDispatcher("/book_add.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    int id = Integer.parseInt(idStr);
                    Book book = bookDAO.getById(id);
                    if (book != null) {
                        req.setAttribute("book", book);
                        req.getRequestDispatcher("/book_edit.jsp").forward(req, resp);
                        return;
                    } else {
                        error = "图书不存在";
                    }
                } catch (NumberFormatException e) {
                    error = "无效的图书ID";
                }
            } else {
                error = "请选择要编辑的图书";
            }
            resp.sendRedirect(req.getContextPath() + "/book/list?error=" + error);
        } else if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    int id = Integer.parseInt(idStr);
                    if (bookDAO.delete(id)) {
                        resp.sendRedirect(req.getContextPath() + "/book/list?success=删除成功");
                    } else {
                        error = "删除失败";
                    }
                } catch (NumberFormatException e) {
                    error = "无效的图书ID";
                }
            } else {
                error = "请选择要删除的图书";
            }
            resp.sendRedirect(req.getContextPath() + "/book/list?error=" + error);
        } else {
            resp.sendRedirect(req.getContextPath() + "/book/list");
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

        String action = req.getParameter("action");
        String error = null;

        if ("add".equals(action)) {
            error = addBook(req);
        } else if ("edit".equals(action)) {
            error = updateBook(req);
        }

        String redirectUrl = req.getContextPath() + "/book/list";
        if (error != null) {
            redirectUrl += "?error=" + error;
        } else {
            redirectUrl += "?success=" + ("add".equals(action) ? "添加成功" : "修改成功");
        }
        resp.sendRedirect(redirectUrl);
    }

    private String addBook(HttpServletRequest req) {
        String isbn = req.getParameter("isbn");
        String title = req.getParameter("title");
        String author = req.getParameter("author");
        String publisher = req.getParameter("publisher");
        String publishDate = req.getParameter("publishDate");
        String priceStr = req.getParameter("price");
        String stockStr = req.getParameter("stock");
        String status = req.getParameter("status");

        if (isbn == null || isbn.trim().isEmpty()) {
            return "ISBN不能为空";
        }
        if (title == null || title.trim().isEmpty()) {
            return "书名不能为空";
        }
        if (author == null || author.trim().isEmpty()) {
            return "作者不能为空";
        }
        if (publisher == null || publisher.trim().isEmpty()) {
            return "出版社不能为空";
        }
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return "价格不能为空";
        }
        if (stockStr == null || stockStr.trim().isEmpty()) {
            return "库存不能为空";
        }

        if (bookDAO.existsIsbn(isbn, null)) {
            return "该ISBN已存在";
        }

        try {
            BigDecimal price = new BigDecimal(priceStr);
            int stock = Integer.parseInt(stockStr);

            Book book = new Book();
            book.setIsbn(isbn);
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            book.setPublishDate(publishDate != null && !publishDate.isEmpty() ? Date.valueOf(publishDate) : null);
            book.setPrice(price);
            book.setStock(stock);
            book.setStatus(status != null ? status : "available");
            book.setCoverUrl("/images/default-book.jpg");

            if (!bookDAO.add(book)) {
                return "添加失败";
            }
        } catch (NumberFormatException e) {
            return "价格或库存格式不正确";
        }

        return null;
    }

    private String updateBook(HttpServletRequest req) {
        String idStr = req.getParameter("id");
        String isbn = req.getParameter("isbn");
        String title = req.getParameter("title");
        String author = req.getParameter("author");
        String publisher = req.getParameter("publisher");
        String publishDate = req.getParameter("publishDate");
        String priceStr = req.getParameter("price");
        String stockStr = req.getParameter("stock");
        String status = req.getParameter("status");

        if (idStr == null || idStr.isEmpty()) {
            return "请选择要修改的图书";
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            return "无效的图书ID";
        }

        if (isbn == null || isbn.trim().isEmpty()) {
            return "ISBN不能为空";
        }
        if (title == null || title.trim().isEmpty()) {
            return "书名不能为空";
        }
        if (author == null || author.trim().isEmpty()) {
            return "作者不能为空";
        }
        if (publisher == null || publisher.trim().isEmpty()) {
            return "出版社不能为空";
        }
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return "价格不能为空";
        }
        if (stockStr == null || stockStr.trim().isEmpty()) {
            return "库存不能为空";
        }

        if (bookDAO.existsIsbn(isbn, id)) {
            return "该ISBN已存在";
        }

        try {
            BigDecimal price = new BigDecimal(priceStr);
            int stock = Integer.parseInt(stockStr);

            Book book = new Book();
            book.setId(id);
            book.setIsbn(isbn);
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            book.setPublishDate(publishDate != null && !publishDate.isEmpty() ? Date.valueOf(publishDate) : null);
            book.setPrice(price);
            book.setStock(stock);
            book.setStatus(status != null ? status : "available");

            Book existing = bookDAO.getById(id);
            if (existing != null) {
                book.setCoverUrl(existing.getCoverUrl());
            }

            if (!bookDAO.update(book)) {
                return "修改失败";
            }
        } catch (NumberFormatException e) {
            return "价格或库存格式不正确";
        }

        return null;
    }
}