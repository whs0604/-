package com.example.servlet;

import com.example.bean.Admin;
import com.example.dao.AdminDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/manage")
public class AdminManageServlet extends HttpServlet {

    private AdminDAO adminDAO = new AdminDAO();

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
                    Admin editAdmin = adminDAO.getById(id);
                    req.setAttribute("editAdmin", editAdmin);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        } else if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    Integer id = Integer.parseInt(idStr);
                    if (!id.equals(admin.getId())) {
                        adminDAO.delete(id);
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            resp.sendRedirect(req.getContextPath() + "/admin/manage");
            return;
        }

        List<Admin> adminList = adminDAO.list();
        req.setAttribute("adminList", adminList);
        req.setAttribute("currentAdmin", admin);
        
        req.getRequestDispatcher("/admin_list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        HttpSession session = req.getSession();
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        
        if ("add".equals(action)) {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String realName = req.getParameter("realName");

            if (username != null && password != null && realName != null 
                && !username.trim().isEmpty() && !password.isEmpty() && !realName.trim().isEmpty()) {
                
                if (!adminDAO.existsUsername(username)) {
                    Admin newAdmin = new Admin();
                    newAdmin.setUsername(username.trim());
                    newAdmin.setPassword(password);
                    newAdmin.setRealName(realName.trim());
                    adminDAO.add(newAdmin);
                }
            }
        } else if ("update".equals(action)) {
            String idStr = req.getParameter("id");
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String realName = req.getParameter("realName");

            if (idStr != null && !idStr.isEmpty() && username != null && realName != null
                && !username.trim().isEmpty() && !realName.trim().isEmpty()) {
                
                try {
                    Integer id = Integer.parseInt(idStr);
                    Admin existingAdmin = adminDAO.getById(id);
                    
                    if (existingAdmin != null) {
                        boolean canUpdate = true;
                        if (!existingAdmin.getUsername().equals(username.trim()) && adminDAO.existsUsername(username.trim())) {
                            canUpdate = false;
                        }
                        
                        if (canUpdate) {
                            Admin updateAdmin = new Admin();
                            updateAdmin.setId(id);
                            updateAdmin.setUsername(username.trim());
                            updateAdmin.setPassword(password.isEmpty() ? existingAdmin.getPassword() : password);
                            updateAdmin.setRealName(realName.trim());
                            adminDAO.update(updateAdmin);
                        }
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }

        resp.sendRedirect(req.getContextPath() + "/admin/manage");
    }
}