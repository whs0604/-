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
import java.util.List;
import java.util.ArrayList;

/**
 * 功能2: 图书信息列表显示功能
 * - 分页展示，每页10条数据
 * 功能3: 按书名或作者关键字模糊查询
 */
@WebServlet("/book/list")
public class BookServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();
    // 功能2: 每页显示10条数据
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        
        // 功能1: 获取Session验证登录状态（支持管理员和读者）
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        Reader reader = (Reader) session.getAttribute("reader");
        if (admin == null && reader == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 功能3: 获取搜索关键字参数
        String keyword = req.getParameter("keyword");
        // 获取分类筛选参数
        String category = req.getParameter("category");
        // 功能2: 获取当前页码参数
        String pageStr = req.getParameter("page");
        int page = 1;
        if (pageStr != null && !pageStr.isEmpty()) {
            try {
                // 功能2: 解析页码
                page = Integer.parseInt(pageStr);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        List<Book> bookList;
        int totalCount;

        // 获取所有分类列表
        List<String> categories = bookDAO.listCategories();
        
        // 功能3: 按书名或作者关键字模糊查询
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 功能3: 使用关键字搜索图书（支持书名和作者模糊匹配）
            bookList = bookDAO.search(keyword.trim(), page, PAGE_SIZE);
            // 功能3: 获取搜索结果总数
            totalCount = bookDAO.searchCount(keyword.trim());
            // 功能3: 保存关键字到请求属性，用于回显
            req.setAttribute("keyword", keyword);
        } else if (category != null && !category.trim().isEmpty()) {
            // 按分类筛选
            bookList = bookDAO.listByCategory(category.trim(), page, PAGE_SIZE);
            totalCount = bookDAO.countByCategory(category.trim());
            req.setAttribute("category", category);
        } else {
            // 功能2: 获取图书列表（分页）
            bookList = bookDAO.list(page, PAGE_SIZE);
            // 功能2: 获取图书总数
            totalCount = bookDAO.count();
        }

        // 功能2: 计算总页数
        int totalPages = (totalCount + PAGE_SIZE - 1) / PAGE_SIZE;

        // 功能2: 保存数据到请求属性
        req.setAttribute("bookList", bookList);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalCount", totalCount);
        req.setAttribute("categories", categories);

        // 功能2: 转发到图书列表页面
        req.getRequestDispatcher("/book_list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
