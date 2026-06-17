<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>AI智能助手 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Microsoft YaHei', Arial, sans-serif;
            background: #f5f7fa;
            min-height: 100vh;
            padding-top: 65px;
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
            font-size: 22px;
            font-weight: 600;
        }
        .nav-btn {
            color: white;
            text-decoration: none;
            padding: 10px 20px;
            border-radius: 6px;
            background: rgba(255, 255, 255, 0.15);
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s ease;
        }
        .nav-btn:hover {
            background: rgba(255, 255, 255, 0.25);
            transform: translateY(-1px);
        }
        .container {
            max-width: 1100px;
            margin: 40px auto;
            padding: 0 20px;
        }
        .tab-container {
            display: flex;
            gap: 12px;
            margin-bottom: 24px;
        }
        .tab {
            padding: 12px 28px;
            background: white;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 500;
            transition: all 0.3s;
            box-shadow: 0 2px 8px rgba(0,0,0,0.06);
        }
        .tab.active {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
        }
        .tab:hover:not(.active) {
            background: #f8fafc;
            transform: translateY(-2px);
        }
        .panel {
            display: none;
            background: white;
            border-radius: 16px;
            box-shadow: 0 8px 32px rgba(0,0,0,0.08);
            overflow: hidden;
        }
        .panel.active {
            display: block;
        }
        .chat-area {
            height: 480px;
            padding: 24px;
            overflow-y: auto;
            background: #fafbfc;
        }
        .chat-area::-webkit-scrollbar {
            width: 6px;
        }
        .chat-area::-webkit-scrollbar-track {
            background: #f1f1f1;
            border-radius: 3px;
        }
        .chat-area::-webkit-scrollbar-thumb {
            background: #c1c1c1;
            border-radius: 3px;
        }
        .message {
            margin-bottom: 20px;
            display: flex;
            gap: 12px;
            animation: fadeIn 0.3s ease;
        }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .message.user {
            flex-direction: row-reverse;
        }
        .message.user .avatar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        .message.user .bubble {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 20px 20px 6px 20px;
        }
        .message.bot .avatar {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
        }
        .message.bot .bubble {
            background: white;
            border: 1px solid #e8e8e8;
            color: #333;
            border-radius: 20px 20px 20px 6px;
        }
        .avatar {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
            font-size: 18px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        .bubble {
            max-width: 78%;
            padding: 16px 20px;
            font-size: 15px;
            line-height: 1.7;
            word-break: break-word;
        }
        .bubble h2 {
            margin: 0 0 12px 0;
            font-size: 18px;
            color: #667eea;
            border-bottom: 2px solid #667eea;
            padding-bottom: 8px;
        }
        .bubble h3 {
            margin: 16px 0 8px 0;
            font-size: 15px;
            color: #764ba2;
        }
        .bubble ul {
            margin: 12px 0;
            padding-left: 20px;
        }
        .bubble li {
            margin: 6px 0;
            line-height: 1.6;
        }
        .bubble p {
            margin: 10px 0;
        }
        .input-area {
            display: flex;
            gap: 12px;
            padding: 20px 24px;
            background: white;
            border-top: 1px solid #f0f0f0;
        }
        .input-area input {
            flex: 1;
            padding: 15px 20px;
            border: 2px solid #e8e8e8;
            border-radius: 30px;
            font-size: 15px;
            transition: all 0.3s;
            background: #fafbfc;
        }
        .input-area input:focus {
            outline: none;
            border-color: #667eea;
            background: white;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }
        .input-area button {
            padding: 15px 32px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 30px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 600;
            transition: all 0.3s;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
        }
        .input-area button:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
        }
        .recommend-list {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
            gap: 20px;
            padding: 24px;
        }
        .book-card {
            background: #fff;
            border-radius: 12px;
            overflow: hidden;
            box-shadow: 0 4px 15px rgba(0,0,0,0.06);
            transition: all 0.3s;
            cursor: pointer;
        }
        .book-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0,0,0,0.1);
        }
        .book-card img {
            width: 100%;
            height: 140px;
            object-fit: cover;
        }
        .book-info {
            padding: 16px;
        }
        .book-info h3 {
            margin: 0 0 6px 0;
            font-size: 15px;
            color: #1a1a1a;
            font-weight: 600;
            line-height: 1.4;
        }
        .book-info p {
            margin: 0 0 8px 0;
            font-size: 13px;
            color: #666;
        }
        .book-reason {
            background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
            border-left: 3px solid #667eea;
            padding: 10px 12px;
            margin: 10px 0;
            border-radius: 0 8px 8px 0;
            font-size: 13px;
            color: #333;
        }
        .book-score {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 8px;
        }
        .score-badge {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 500;
        }
        .type-badge {
            background: #e8f5e9;
            color: #2e7d32;
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 12px;
        }
        .scenario-input {
            width: 100%;
            padding: 15px 20px;
            border: 2px solid #e8e8e8;
            border-radius: 12px;
            font-size: 15px;
            margin-bottom: 16px;
            background: #fafbfc;
            transition: all 0.3s;
        }
        .scenario-input:focus {
            outline: none;
            border-color: #667eea;
            background: white;
        }
        .btn-primary {
            width: 100%;
            padding: 14px 20px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 12px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 600;
            transition: all 0.3s;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
            margin-bottom: 20px;
        }
        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
        }
        .content-panel {
            padding: 24px;
        }
        .content-input-group {
            display: flex;
            gap: 12px;
            margin-bottom: 16px;
        }
        .content-input-group input {
            flex: 1;
            padding: 14px 18px;
            border: 2px solid #e8e8e8;
            border-radius: 10px;
            font-size: 14px;
            background: #fafbfc;
            transition: all 0.3s;
        }
        .content-input-group input:focus {
            outline: none;
            border-color: #667eea;
            background: white;
        }
        .btn-group {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
        }
        .btn-group button {
            flex: 1;
            padding: 12px 16px;
            background: white;
            border: 2px solid #e8e8e8;
            border-radius: 10px;
            cursor: pointer;
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s;
        }
        .btn-group button:hover {
            border-color: #667eea;
            color: #667eea;
            background: #f8fafc;
        }
        .result-box {
            background: #f8fafc;
            border-radius: 12px;
            padding: 20px;
            font-size: 14px;
            line-height: 1.8;
            color: #333;
        }
        .result-box h3 {
            color: #667eea;
            margin: 0 0 12px 0;
            font-size: 16px;
        }
        .tags-container {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            margin-top: 12px;
        }
        .tag {
            padding: 6px 14px;
            background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
            color: #4338ca;
            border-radius: 20px;
            font-size: 13px;
            font-weight: 500;
            transition: all 0.3s;
        }
        .tag:hover {
            transform: translateY(-2px);
            box-shadow: 0 2px 8px rgba(67, 56, 202, 0.2);
        }
        .loading {
            text-align: center;
            padding: 40px;
            color: #999;
        }
        .loading::after {
            content: '';
            animation: dots 1.5s infinite;
        }
        @keyframes dots {
            0%, 20% { content: '.'; }
            40% { content: '..'; }
            60%, 100% { content: '...'; }
        }
        .list-item {
            padding: 6px 0 6px 20px;
            position: relative;
            line-height: 1.7;
        }
        .list-item::before {
            content: '•';
            position: absolute;
            left: 0;
            color: #667eea;
            font-weight: bold;
        }
        .feature {
            padding: 10px 15px;
            background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
            border-left: 4px solid #f59e0b;
            border-radius: 0 8px 8px 0;
            margin: 12px 0;
        }
        .feature strong {
            color: #92400e;
        }
        .section-title {
            margin: 16px 0 12px 0;
            padding-bottom: 8px;
            border-bottom: 2px solid #667eea;
            font-size: 17px;
            font-weight: 600;
            color: #1f2937;
        }
        .book-recommend-item {
            display: flex;
            gap: 16px;
            padding: 16px;
            border-bottom: 1px solid #f0f0f0;
            transition: background 0.3s;
        }
        .book-recommend-item:hover {
            background: #f9fafb;
        }
        .book-recommend-item:last-child {
            border-bottom: none;
        }
        .book-recommend-item img {
            width: 100px;
            height: 130px;
            object-fit: cover;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        .book-recommend-info {
            flex: 1;
        }
        .book-recommend-info h4 {
            margin: 0 0 6px 0;
            font-size: 16px;
            color: #1f2937;
        }
        .book-recommend-info .book-author {
            color: #6b7280;
            font-size: 14px;
            margin-bottom: 8px;
        }
        .book-recommend-info .book-features {
            font-size: 13px;
            color: #374151;
            line-height: 1.6;
        }
        .book-recommend-info .book-features strong {
            color: #059669;
        }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>📚 图书馆管理系统</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/book/list">图书管理</a>
            <a href="<%= request.getContextPath() %>/admin/manage">管理员管理</a>
            <a href="<%= request.getContextPath() %>/reader/manage">读者管理</a>
            <a href="<%= request.getContextPath() %>/borrow/records">借阅记录</a>
            <a href="<%= request.getContextPath() %>/admin/reservation">预约管理</a>
            <a href="<%= request.getContextPath() %>/admin/ai" class="nav-ai active">🤖 AI助手</a>
            <span class="user-info">欢迎，<%= ((com.example.bean.Admin) session.getAttribute("admin")).getRealName() %></span>
            <a href="<%= request.getContextPath() %>/logout" class="nav-logout">退出登录</a>
        </div>
    </div>
    
    <div class="container">
        <div class="tab-container">
            <button class="tab active" onclick="showPanel('chat')">智能问答</button>
            <button class="tab" onclick="showPanel('recommend')">智能推荐</button>
            <button class="tab" onclick="showPanel('content')">内容增强</button>
        </div>
        
        <div id="chat" class="panel active">
            <div class="chat-area" id="chatArea">
                <div class="message bot">
                    <div class="avatar">AI</div>
                    <div class="bubble">
                        <h2>管理员智能助手</h2>
                        <p>您好！我是您的图书馆管理员智能助手，可以实时查询数据库，帮助您：</p>
                        <ul>
                            <li>📚 查询馆藏图书数量、分类统计、库存状态</li>
                            <li>📈 分析热门图书、借阅排行、读者活跃度</li>
                            <li>📋 查看预约统计、逾期情况、今日数据</li>
                            <li>💡 基于数据提供运营建议和决策支持</li>
                        </ul>
                        <p>请问有什么可以帮您？例如："图书馆有多少本书？"、"哪些书借阅最多？"</p>
                    </div>
                </div>
            </div>
            <div class="input-area">
                <input type="text" id="chatInput" placeholder="输入您的问题..." onkeypress="if(event.key==='Enter')sendMessage()">
                <button onclick="sendMessage()">发送</button>
            </div>
        </div>
        
        <div id="recommend" class="panel">
            <div class="content-panel">
                <h2 style="margin: 0 0 16px 0; color: #333; font-size: 18px;">场景化推荐</h2>
                <input type="text" class="scenario-input" id="scenarioInput" placeholder="输入学习场景，如：备考计算机考研、入门Python、Java进阶...">
                <button class="btn-primary" onclick="getScenarioRecommend()">获取推荐书单</button>
                <div id="recommendList">
                    <div class="loading">输入场景开始推荐</div>
                </div>
            </div>
        </div>
        
        <div id="content" class="panel">
            <div class="content-panel">
                <h2 style="margin: 0 0 16px 0; color: #333; font-size: 18px;">图书内容增强</h2>
                <div class="content-input-group">
                    <input type="text" id="bookTitle" placeholder="书名">
                    <input type="text" id="bookAuthor" placeholder="作者（可选）">
                </div>
                <div class="btn-group">
                    <button onclick="generateSummary()">生成摘要</button>
                    <button onclick="generateTags()">生成标签</button>
                    <button onclick="findSimilar()">查找相似</button>
                </div>
                <div id="contentResult"></div>
            </div>
        </div>
    </div>
    
    <script>
        var contextPath = '<%= request.getContextPath() %>';
        function getCoverUrl(coverUrl) {
            if (coverUrl && coverUrl.length > 0) {
                if (coverUrl.indexOf('http') === 0) return coverUrl;
                if (coverUrl.charAt(0) === '/') return contextPath + coverUrl;
                return contextPath + '/' + coverUrl;
            }
            return 'https://picsum.photos/seed/default/200/280';
        }
        
        function formatAnswer(answer) {
            if (!answer) return '';
            
            answer = answer.replace(/[#*`~^<>\\]+/g, '');
            
            answer = answer.replace(/[^\u4e00-\u9fa5a-zA-Z0-9.,，。；;：:()（）《》\"'\-/、·\s]/g, '');
            
            answer = answer.replace(/“|”/g, '"').replace(/‘|’/g, "'");
            
            answer = answer.replace(/^[\s\u3000]+|[\s\u3000]+$/gm, '');
            
            answer = answer.replace(/^\s*一、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            answer = answer.replace(/^\s*二、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            answer = answer.replace(/^\s*三、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            answer = answer.replace(/^\s*四、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            answer = answer.replace(/^\s*五、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            
            answer = answer.replace(/^\s*\*\s*(.*)$/gm, '<div class="list-item">$1</div>');
            answer = answer.replace(/^\s*[-•●]\s*(.*)$/gm, '<div class="list-item">$1</div>');
            answer = answer.replace(/^\s*\d+\.\s*(.*)$/gm, '<div class="list-item">$1</div>');
            
            answer = answer.replace(/特点[:：]\s*(.*)$/gm, '<div class="feature"><strong>特点：</strong>$1</div>');
            answer = answer.replace(/推荐理由[:：]\s*(.*)$/gm, '<div class="feature"><strong>推荐理由：</strong>$1</div>');
            answer = answer.replace(/亮点[:：]\s*(.*)$/gm, '<div class="feature"><strong>亮点：</strong>$1</div>');
            
            answer = answer.replace(/\n/g, '<br>');
            
            return answer;
        }
        
        function showPanel(panelId) {
            document.querySelectorAll('.tab').forEach(function(tab) { tab.classList.remove('active'); });
            document.querySelectorAll('.panel').forEach(function(panel) { panel.classList.remove('active'); });
            event.target.classList.add('active');
            document.getElementById(panelId).classList.add('active');
        }
        
        function sendMessage() {
            var input = document.getElementById('chatInput');
            var question = input.value.trim();
            if (!question) return;
            
            var chatArea = document.getElementById('chatArea');
            chatArea.innerHTML += '<div class="message user"><div class="avatar">U</div><div class="bubble">' + escapeHtml(question) + '</div></div>';
            input.value = '';
            
            var loadingDiv = document.createElement('div');
            loadingDiv.className = 'message bot';
            loadingDiv.innerHTML = '<div class="avatar">AI</div><div class="bubble"><div class="loading">正在思考</div></div>';
            chatArea.appendChild(loadingDiv);
            chatArea.scrollTop = chatArea.scrollHeight;
            
            fetch(contextPath + '/admin/ai', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'question=' + encodeURIComponent(question)
            }).then(function(res) { return res.json(); }).then(function(data) {
                loadingDiv.remove();
                var answer = data.answer || '抱歉，我暂时无法回答这个问题。';
                chatArea.innerHTML += '<div class="message bot"><div class="avatar">AI</div><div class="bubble">' + formatAnswer(answer) + '</div></div>';
                chatArea.scrollTop = chatArea.scrollHeight;
            }).catch(function(error) {
                loadingDiv.remove();
                chatArea.innerHTML += '<div class="message bot"><div class="avatar">AI</div><div class="bubble"><p>网络错误，请稍后重试。</p></div></div>';
                chatArea.scrollTop = chatArea.scrollHeight;
            });
        }
        
        function getScenarioRecommend() {
            var scenario = document.getElementById('scenarioInput').value.trim();
            if (!scenario) {
                alert('请输入学习场景');
                return;
            }
            
            var listDiv = document.getElementById('recommendList');
            listDiv.innerHTML = '<div class="loading">正在为您推荐</div>';
            
            fetch(contextPath + '/api/recommend?type=scenario&query=' + encodeURIComponent(scenario))
                .then(function(res) { return res.json(); })
                .then(function(data) {
                    if (data.success && data.data && data.data.length > 0) {
                        var html = '';
                        for (var i = 0; i < data.data.length; i++) {
                            var rec = data.data[i];
                            var book = rec.book;
                            if (!book) continue;
                            
                            var scorePercent = Math.round(rec.score * 100);
                            
                            html += '<div class="book-recommend-item" onclick="viewBookDetail(' + book.id + ')">' +
                                '<img src="' + getCoverUrl(book.coverUrl) + '" alt="' + escapeHtml(book.title) + '">' +
                                '<div class="book-recommend-info">' +
                                '<h4>' + escapeHtml(book.title) + '</h4>' +
                                '<div class="book-author">' + escapeHtml(book.author || '未知作者') + '</div>';
                            
                            if (rec.reason) {
                                html += '<div class="book-features"><strong>推荐理由：</strong>' + escapeHtml(rec.reason) + '</div>';
                            }
                            
                            if (book.tags && book.tags.length > 0) {
                                html += '<div class="book-features"><strong>标签：</strong>' + escapeHtml(book.tags.join('、')) + '</div>';
                            }
                            
                            html += '</div></div>';
                        }
                        listDiv.innerHTML = '<div style="padding: 16px;">' + html + '</div>';
                    } else {
                        listDiv.innerHTML = '<div class="loading">未找到相关推荐，您可以尝试其他场景</div>';
                    }
                })
                .catch(function(error) {
                    listDiv.innerHTML = '<div class="loading">推荐服务暂时不可用</div>';
                });
        }
        
        function getRecommendTypeText(type) {
            var types = {
                'hot': '热门推荐',
                'new': '新书上架',
                'history': '个性推荐',
                'scenario': '场景推荐',
                'similar': '相似推荐',
                'random': '猜你喜欢'
            };
            return types[type] || '推荐';
        }
        
        function viewBookDetail(bookId) {
            window.location.href = contextPath + '/book/detail?id=' + bookId;
        }
        
        function generateSummary() {
            var title = document.getElementById('bookTitle').value.trim();
            if (!title) {
                alert('请输入书名');
                return;
            }
            
            var resultDiv = document.getElementById('contentResult');
            resultDiv.innerHTML = '<div class="loading">正在生成摘要</div>';
            
            fetch(contextPath + '/api/content', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=summary&bookTitle=' + encodeURIComponent(title)
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.data) {
                    var summary = data.data.summary || '暂无摘要';
                    resultDiv.innerHTML = '<div class="result-box"><h3>内容摘要</h3>' + formatAnswer(summary) + '</div>';
                } else {
                    resultDiv.innerHTML = '<div class="loading">生成失败</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading">服务暂时不可用</div>';
            });
        }
        
        function generateTags() {
            var title = document.getElementById('bookTitle').value.trim();
            var author = document.getElementById('bookAuthor').value.trim();
            if (!title) {
                alert('请输入书名');
                return;
            }
            
            var resultDiv = document.getElementById('contentResult');
            resultDiv.innerHTML = '<div class="loading">正在生成标签</div>';
            
            fetch(contextPath + '/api/content', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=tags&bookTitle=' + encodeURIComponent(title) + '&author=' + encodeURIComponent(author)
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.data && data.data.tags) {
                    var tags = data.data.tags;
                    var html = '<div class="result-box"><h3>分类标签</h3><div class="tags-container">';
                    for (var i = 0; i < tags.length; i++) {
                        html += '<span class="tag">' + escapeHtml(tags[i]) + '</span>';
                    }
                    html += '</div></div>';
                    resultDiv.innerHTML = html;
                } else {
                    resultDiv.innerHTML = '<div class="loading">生成失败</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading">服务暂时不可用</div>';
            });
        }
        
        function findSimilar() {
            var title = document.getElementById('bookTitle').value.trim();
            if (!title) {
                alert('请输入书名');
                return;
            }
            
            var resultDiv = document.getElementById('contentResult');
            resultDiv.innerHTML = '<div class="loading">正在查找相似图书</div>';
            
            fetch(contextPath + '/api/content', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=similar&bookTitle=' + encodeURIComponent(title)
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.data && data.data.similarBooks && data.data.similarBooks.length > 0) {
                    var books = data.data.similarBooks;
                    var html = '<div class="result-box"><h3>相似图书</h3><div class="recommend-list">';
                    for (var i = 0; i < books.length; i++) {
                        var book = books[i];
                        html += '<div class="book-card" onclick="viewBookDetail(' + book.id + ')">' +
                            '<img src="' + getCoverUrl(book.coverUrl) + '" alt="' + escapeHtml(book.title) + '">' +
                            '<div class="book-info">' +
                            '<h3>' + escapeHtml(book.title) + '</h3>' +
                            '<p>' + escapeHtml(book.author || '未知作者') + '</p>' +
                            '</div></div>';
                    }
                    html += '</div></div>';
                    resultDiv.innerHTML = html;
                } else {
                    resultDiv.innerHTML = '<div class="loading">未找到相似图书</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading">服务暂时不可用</div>';
            });
        }
        
        function escapeHtml(text) {
            if (!text) return '';
            var div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }
    </script>
</body>
</html>




