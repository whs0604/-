package com.example.filter;

import com.example.bean.Admin;
import com.example.bean.Reader;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 功能5: 登录拦截器功能
 * 未登录用户禁止访问后台页面
 * 放行登录页、登录接口等无需拦截的资源
 * 依靠Session判断登录状态
 */
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        // 功能5: 类型转换（ServletRequest/Response转换为HTTP类型）
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 功能5: 获取请求路径
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        // 功能5: 定义无需拦截的路径白名单（放行登录页、登录接口、注册页、静态资源等）
        String[] excludePaths = {
            "/login.jsp",    // 登录页面
            "/login",        // 登录接口
            "/register.jsp", // 注册页面
            "/register",     // 注册接口
            "/index.jsp",    // 首页
            "/ai_assistant.jsp", // AI助手页面
            "/WEB-INF/",     // WEB-INF目录（包含JSP编译文件）
            "/css/",         // CSS样式文件
            "/js/",          // JavaScript文件
            "/images/",      // 图片资源
            "/resources/",   // 资源文件
            "/api/"          // API接口（AI推荐、问答等）
        };
        
        // 功能5: 判断是否为无需拦截的路径
        boolean isExclude = false;
        for (String path : excludePaths) {
            if (requestURI.contains(path)) {
                isExclude = true;
                break;
            }
        }
        
        // 功能5: 如果是排除路径，直接放行
        if (isExclude) {
            chain.doFilter(request, response);
            return;
        }
        
        // 功能5: 检查登录状态（依靠Session判断）
        HttpSession session = httpRequest.getSession(false);
        boolean isLoggedIn = false;
        
        if (session != null) {
            // 功能5: 获取Session中的管理员登录信息
            Admin admin = (Admin) session.getAttribute("admin");
            // 功能5: 获取Session中的读者登录信息
            Reader reader = (Reader) session.getAttribute("reader");
            
            // 功能5: 管理员或读者任意一方登录即可
            if (admin != null || reader != null) {
                isLoggedIn = true;
            }
        }
        
        // 功能5: 已登录，放行请求
        if (isLoggedIn) {
            chain.doFilter(request, response);
        } else {
            // 功能5: 未登录
            if (requestURI.contains("/api/")) {
                // API请求返回JSON错误
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                // 页面请求重定向到登录页
                httpResponse.sendRedirect(contextPath + "/login.jsp");
            }
        }
    }

    @Override
    public void destroy() {
    }
}
