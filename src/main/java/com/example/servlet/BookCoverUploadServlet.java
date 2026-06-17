package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Book;
import com.example.dao.BookDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@WebServlet("/book/upload")
@MultipartConfig(maxFileSize = 1024 * 1024 * 10) // 最大10MB
public class BookCoverUploadServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String bookIdStr = req.getParameter("id");
        if (bookIdStr == null || bookIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
            return;
        }

        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            Book book = bookDAO.getById(bookId);
            req.setAttribute("book", book);
            req.getRequestDispatcher("/book_upload.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String bookIdStr = req.getParameter("bookId");
        if (bookIdStr == null || bookIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
            return;
        }

        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            
            // 获取上传的文件
            Part filePart = req.getPart("coverImage");
            if (filePart != null && filePart.getSize() > 0) {
                // 获取文件扩展名
                String fileName = filePart.getSubmittedFileName();
                String extension = fileName.substring(fileName.lastIndexOf("."));
                
                // 生成唯一文件名
                String newFileName = UUID.randomUUID().toString() + extension;
                
                // 定义存储路径
                String uploadPath = getServletContext().getRealPath("/uploads");
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }
                
                // 保存文件
                Path filePath = Path.of(uploadPath, newFileName);
                try (InputStream inputStream = filePart.getInputStream()) {
                    Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
                
                // 更新数据库中的封面URL
                String coverUrl = req.getContextPath() + "/uploads/" + newFileName;
                bookDAO.updateCoverUrl(bookId, coverUrl);
                
                req.setAttribute("success", "封面上传成功！");
            } else {
                req.setAttribute("error", "请选择要上传的图片");
            }
            
            Book book = bookDAO.getById(bookId);
            req.setAttribute("book", book);
            req.getRequestDispatcher("/book_upload.jsp").forward(req, resp);
            
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }
    }
}