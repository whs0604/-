<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%@ page import="java.util.List" %>
<html>
<head>
    <title>读者管理 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: #f5f7fa;
            margin: 0;
            padding: 65px 0 0 0;
        }
        .header {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            z-index: 1000;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 12px 40px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 15px rgba(0,0,0,0.1);
        }
        .header h1 {
            margin: 0;
            font-size: 22px;
        }
        .header .user-info {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .header .user-info span {
            font-size: 14px;
        }
        .header .nav-btn {
            color: white;
            text-decoration: none;
            padding: 8px 16px;
            border-radius: 6px;
            background: rgba(255, 255, 255, 0.15);
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            position: relative;
            border: none;
            cursor: pointer;
        }
        .header .nav-btn:hover {
            background: rgba(255, 255, 255, 0.25);
            transform: translateY(-1px);
        }
        .header .nav-btn.active {
            background: rgba(255, 255, 255, 0.3);
        }
        .container {
            padding: 30px;
            max-width: 1200px;
            margin: 0 auto;
        }
        .card {
            background: white;
            border-radius: 12px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            padding: 25px;
        }
        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
            padding-bottom: 15px;
            border-bottom: 1px solid #eee;
        }
        .card-header h2 {
            margin: 0;
            font-size: 18px;
            color: #333;
        }
        .btn {
            padding: 8px 16px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        .btn-primary:hover {
            transform: translateY(-1px);
            box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
        }
        .btn-success {
            background: #22c55e;
            color: white;
        }
        .btn-success:hover {
            background: #16a34a;
        }
        .btn-warning {
            background: #f59e0b;
            color: white;
        }
        .btn-warning:hover {
            background: #d97706;
        }
        .btn-danger {
            background: #ef4444;
            color: white;
        }
        .btn-danger:hover {
            background: #dc2626;
        }
        .btn-sm {
            padding: 5px 12px;
            font-size: 13px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }
        th {
            background: #f8fafc;
            font-weight: 600;
            color: #666;
        }
        tr:hover {
            background: #f8fafc;
        }
        .status-active {
            color: #22c55e;
            font-weight: 500;
        }
        .status-inactive {
            color: #ef4444;
            font-weight: 500;
        }
        .modal-overlay {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0,0,0,0.5);
            justify-content: center;
            align-items: center;
            z-index: 1000;
        }
        .modal-overlay.show {
            display: flex;
        }
        .modal {
            background: white;
            border-radius: 12px;
            padding: 25px;
            width: 100%;
            max-width: 450px;
            position: relative;
            max-height: 90vh;
            overflow-y: auto;
        }
        .modal h3 {
            margin: 0 0 20px 0;
            font-size: 18px;
            color: #333;
        }
        .modal-close {
            position: absolute;
            top: 15px;
            right: 15px;
            cursor: pointer;
            font-size: 20px;
            color: #999;
        }
        .form-group {
            margin-bottom: 15px;
        }
        .form-group label {
            display: block;
            margin-bottom: 6px;
            font-weight: 500;
            color: #333;
        }
        .form-group input {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #ddd;
            border-radius: 6px;
            font-size: 14px;
            box-sizing: border-box;
        }
        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }
        .form-group select {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #ddd;
            border-radius: 6px;
            font-size: 14px;
            box-sizing: border-box;
        }
        .form-group select:focus {
            outline: none;
            border-color: #667eea;
        }
        .form-actions {
            display: flex;
            gap: 10px;
            margin-top: 20px;
            justify-content: flex-end;
        }
        .text-center {
            text-align: center;
        }
        .text-muted {
            color: #999;
        }
        .gender-options {
            display: flex;
            gap: 20px;
        }
        .gender-option {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .gender-option input {
            width: auto !important;
        }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <a href="${pageContext.request.contextPath}/book/list"  >图书管理</a>
            <a href="${pageContext.request.contextPath}/admin/manage"  >管理员管理</a>
            <a href="${pageContext.request.contextPath}/reader/manage" class="active">读者管理</a>
            <a href="${pageContext.request.contextPath}/borrow/records"  >借阅记录</a>
            <a href="${pageContext.request.contextPath}/admin/reservation"  >预约管理</a>
            <a href="${pageContext.request.contextPath}/admin/ai" class="nav-ai" >🤖 AI助手</a>
            <span class="user-info">欢迎，<%= ((com.example.bean.Admin) session.getAttribute("admin")).getRealName() %></span>
            <a href="${pageContext.request.contextPath}/logout" class="nav-logout">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="card">
            <div class="card-header">
                <h2>读者列表</h2>
                <button class="btn btn-primary" onclick="openAddModal()">添加读者</button>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>读者编号</th>
                        <th>姓名</th>
                        <th>性别</th>
                        <th>电话</th>
                        <th>邮箱</th>
                        <th>状态</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <% 
                    List<Reader> readerList = (List<Reader>) request.getAttribute("readerList");
                    if (readerList != null && !readerList.isEmpty()) {
                        for (Reader reader : readerList) {
                    %>
                    <tr>
                        <td><%= reader.getId() %></td>
                        <td><%= reader.getReaderNo() %></td>
                        <td><%= reader.getName() %></td>
                        <td><%= "male".equals(reader.getGender()) ? "男" : "female".equals(reader.getGender()) ? "女" : "其他" %></td>
                        <td><%= reader.getPhone() != null ? reader.getPhone() : "" %></td>
                        <td><%= reader.getEmail() != null ? reader.getEmail() : "" %></td>
                        <td><span class="<%= "active".equals(reader.getStatus()) ? "status-active" : "status-inactive" %>"><%= "active".equals(reader.getStatus()) ? "正常" : "禁用" %></span></td>
                        <td>
                            <button class="btn btn-warning btn-sm" onclick="openEditModal(<%= reader.getId() %>)">编辑</button>
                            <button class="btn btn-danger btn-sm" onclick="confirmDelete(<%= reader.getId() %>)">删除</button>
                        </td>
                    </tr>
                    <% 
                        }
                    } else {
                    %>
                    <tr>
                        <td colspan="8" class="text-center text-muted">暂无读者数据</td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>

    <div class="modal-overlay" id="addModal">
        <div class="modal">
            <span class="modal-close" onclick="closeModal('addModal')">&times;</span>
            <h3>添加读者</h3>
            <form action="${pageContext.request.contextPath}/reader/manage" method="post">
                <input type="hidden" name="action" value="add">
                <div class="form-group">
                    <label>读者编号</label>
                    <input type="text" name="readerNo" placeholder="请输入读者编号" required>
                </div>
                <div class="form-group">
                    <label>密码</label>
                    <input type="password" name="password" placeholder="请输入密码" required>
                </div>
                <div class="form-group">
                    <label>姓名</label>
                    <input type="text" name="name" placeholder="请输入姓名" required>
                </div>
                <div class="form-group">
                    <label>性别</label>
                    <select name="gender">
                        <option value="male">男</option>
                        <option value="female">女</option>
                        <option value="other">其他</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>联系电话</label>
                    <input type="text" name="phone" placeholder="请输入联系电话">
                </div>
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" name="email" placeholder="请输入邮箱地址">
                </div>
                <div class="form-actions">
                    <button type="button" class="btn btn-default" onclick="closeModal('addModal')">取消</button>
                    <button type="submit" class="btn btn-success">添加</button>
                </div>
            </form>
        </div>
    </div>

    <div class="modal-overlay" id="editModal">
        <div class="modal">
            <span class="modal-close" onclick="closeModal('editModal')">&times;</span>
            <h3>编辑读者</h3>
            <form action="${pageContext.request.contextPath}/reader/manage" method="post">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="id" id="editId">
                <div class="form-group">
                    <label>读者编号</label>
                    <input type="text" name="readerNo" id="editReaderNo" placeholder="请输入读者编号" required>
                </div>
                <div class="form-group">
                    <label>密码（不填则保持不变）</label>
                    <input type="password" name="password" placeholder="请输入新密码">
                </div>
                <div class="form-group">
                    <label>姓名</label>
                    <input type="text" name="name" id="editName" placeholder="请输入姓名" required>
                </div>
                <div class="form-group">
                    <label>性别</label>
                    <select name="gender" id="editGender">
                        <option value="male">男</option>
                        <option value="female">女</option>
                        <option value="other">其他</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>联系电话</label>
                    <input type="text" name="phone" id="editPhone" placeholder="请输入联系电话">
                </div>
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" name="email" id="editEmail" placeholder="请输入邮箱地址">
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select name="status" id="editStatus">
                        <option value="active">正常</option>
                        <option value="inactive">禁用</option>
                    </select>
                </div>
                <div class="form-actions">
                    <button type="button" class="btn btn-default" onclick="closeModal('editModal')">取消</button>
                    <button type="submit" class="btn btn-success">保存</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        function openAddModal() {
            document.getElementById('addModal').classList.add('show');
        }

        function openEditModal(id) {
            var xhr = new XMLHttpRequest();
            xhr.open('GET', '${pageContext.request.contextPath}/reader/manage?action=edit&id=' + id, true);
            xhr.onreadystatechange = function() {
                if (xhr.readyState == 4 && xhr.status == 200) {
                    var reader = getReaderData(id);
                    if (reader) {
                        document.getElementById('editId').value = reader.id;
                        document.getElementById('editReaderNo').value = reader.readerNo;
                        document.getElementById('editName').value = reader.name;
                        document.getElementById('editGender').value = reader.gender;
                        document.getElementById('editPhone').value = reader.phone || '';
                        document.getElementById('editEmail').value = reader.email || '';
                        document.getElementById('editStatus').value = reader.status;
                        document.getElementById('editModal').classList.add('show');
                    }
                }
            };
            xhr.send();
            
            function getReaderData(id) {
                var readers = [
                    <% for (Reader r : readerList) { %>
                    { id: <%= r.getId() %>, readerNo: '<%= r.getReaderNo() %>', name: '<%= r.getName() %>', 
                      gender: '<%= r.getGender() %>', phone: '<%= r.getPhone() %>', email: '<%= r.getEmail() %>', status: '<%= r.getStatus() %>' },
                    <% } %>
                ];
                return readers.find(function(r) { return r.id == id; });
            }
        }

        function closeModal(modalId) {
            document.getElementById(modalId).classList.remove('show');
        }

        function confirmDelete(id) {
            if (confirm('确定要删除该读者吗？')) {
                window.location.href = '${pageContext.request.contextPath}/reader/manage?action=delete&id=' + id;
            }
        }

        document.addEventListener('click', function(e) {
            if (e.target.classList.contains('modal-overlay')) {
                e.target.classList.remove('show');
            }
        });
    </script>
</body>
</html>





