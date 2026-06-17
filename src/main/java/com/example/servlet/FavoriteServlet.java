package com.example.servlet;

import com.example.bean.Favorite;
import com.example.bean.Reader;
import com.example.dao.FavoriteDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/reader/favorite")
public class FavoriteServlet extends HttpServlet {
    private FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setAttribute("favorites", favoriteDAO.listByReaderId(reader.getId()));
        req.getRequestDispatcher("/reader_favorite.jsp").forward(req, resp);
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
                if ("add".equals(action) && !favoriteDAO.exists(reader.getId(), bookId)) {
                    Favorite fav = new Favorite();
                    fav.setReaderId(reader.getId());
                    fav.setBookId(bookId);
                    favoriteDAO.add(fav);
                } else if ("delete".equals(action)) {
                    favoriteDAO.deleteByReaderAndBook(reader.getId(), bookId);
                }
            } catch (NumberFormatException e) { e.printStackTrace(); }
        }
        String referer = req.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            resp.sendRedirect(referer);
        } else {
            resp.sendRedirect(req.getContextPath() + "/reader/favorite");
        }
    }
}
