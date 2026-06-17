package com.example.servlet;

import com.example.bean.Admin;
import com.example.bean.Reader;
import com.example.dao.ReaderDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/reader/manage")
public class ReaderManageServlet extends HttpServlet {

    private ReaderDAO readerDAO = new ReaderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        
        if ("edit".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    Integer id = Integer.parseInt(idStr);
                    Reader editReader = readerDAO.getById(id);
                    req.setAttribute("editReader", editReader);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        } else if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    Integer id = Integer.parseInt(idStr);
                    readerDAO.delete(id);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            resp.sendRedirect(req.getContextPath() + "/reader/manage");
            return;
        }

        List<Reader> readerList = readerDAO.list();
        req.setAttribute("readerList", readerList);
        
        req.getRequestDispatcher("/reader_list.jsp").forward(req, resp);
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
        
        if ("add".equals(action)) {
            String readerNo = req.getParameter("readerNo");
            String password = req.getParameter("password");
            String name = req.getParameter("name");
            String gender = req.getParameter("gender");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");

            if (readerNo != null && password != null && name != null 
                && !readerNo.trim().isEmpty() && !password.isEmpty() && !name.trim().isEmpty()) {
                
                if (!readerDAO.existsReaderNo(readerNo)) {
                    Reader reader = new Reader();
                    reader.setReaderNo(readerNo.trim());
                    reader.setPassword(password);
                    reader.setName(name.trim());
                    reader.setGender(gender != null ? gender : "other");
                    reader.setPhone(phone);
                    reader.setEmail(email);
                    reader.setStatus("active");
                    readerDAO.add(reader);
                }
            }
        } else if ("update".equals(action)) {
            String idStr = req.getParameter("id");
            String readerNo = req.getParameter("readerNo");
            String password = req.getParameter("password");
            String name = req.getParameter("name");
            String gender = req.getParameter("gender");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");
            String status = req.getParameter("status");

            if (idStr != null && !idStr.isEmpty() && readerNo != null && name != null
                && !readerNo.trim().isEmpty() && !name.trim().isEmpty()) {
                
                try {
                    Integer id = Integer.parseInt(idStr);
                    Reader existingReader = readerDAO.getById(id);
                    
                    if (existingReader != null) {
                        boolean canUpdate = true;
                        if (!existingReader.getReaderNo().equals(readerNo.trim()) && readerDAO.existsReaderNo(readerNo.trim())) {
                            canUpdate = false;
                        }
                        
                        if (canUpdate) {
                            Reader updateReader = new Reader();
                            updateReader.setId(id);
                            updateReader.setReaderNo(readerNo.trim());
                            updateReader.setPassword(password.isEmpty() ? existingReader.getPassword() : password);
                            updateReader.setName(name.trim());
                            updateReader.setGender(gender != null ? gender : "other");
                            updateReader.setPhone(phone);
                            updateReader.setEmail(email);
                            updateReader.setStatus(status != null ? status : "active");
                            readerDAO.update(updateReader);
                        }
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }

        resp.sendRedirect(req.getContextPath() + "/reader/manage");
    }
}