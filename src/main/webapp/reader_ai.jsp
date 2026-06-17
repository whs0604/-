<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.Reader" %>
<%
    Reader reader = (Reader) session.getAttribute("reader");
    if (reader == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
    if (unreadCount == null) unreadCount = 0;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI智能助手 - 图书馆管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; min-height: 100vh; padding-top: 65px; }
        .header { position: fixed; top: 0; left: 0; right: 0; z-index: 1000; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 12px 40px; display: flex; justify-content: space-between; align-items: center; color: white; box-shadow: 0 2px 15px rgba(0,0,0,0.1); }
        .header h1 { color: white; font-size: 22px; }
        .nav { display: flex; gap: 8px; align-items: center; }
        .nav a { padding: 8px 16px; background: rgba(255,255,255,0.15); color: white; text-decoration: none; border-radius: 6px; font-size: 14px; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); position: relative; }
        .nav a:hover { background: rgba(255,255,255,0.25); transform: translateY(-1px); box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        .nav a.active { background: rgba(255,255,255,0.3); box-shadow: 0 2px 8px rgba(0,0,0,0.12); }
        .nav a.active::after { content: ''; position: absolute; bottom: -12px; left: 50%; transform: translateX(-50%); width: 0; height: 0; border-left: 8px solid transparent; border-right: 8px solid transparent; border-top: 8px solid rgba(255,255,255,0.3); }
        .container { max-width: 1100px; margin: 20px auto; padding: 0 20px; }
        .panel-wrapper { background: white; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.08); overflow: hidden; }
        .tab-bar { display: flex; border-bottom: 1px solid #eee; background: #fafbfc; }
        .tab { padding: 15px 28px; cursor: pointer; font-size: 14px; color: #555; transition: all 0.3s; border-bottom: 3px solid transparent; }
        .tab.active { color: #667eea; border-bottom-color: #667eea; background: white; font-weight: 600; }
        .content-area { padding: 30px; min-height: 450px; }

        /* Chat */
        .chat-area { height: 420px; padding: 20px; overflow-y: auto; background: #f8f9ff; border-radius: 10px; margin-bottom: 20px; }
        .message { margin-bottom: 15px; display: flex; gap: 12px; animation: fadeIn 0.3s ease; }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
        .message.user { flex-direction: row-reverse; }
        .avatar { width: 40px; height: 40px; border-radius: 50%; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; display: flex; align-items: center; justify-content: center; flex-shrink: 0; font-size: 14px; font-weight: 600; }
        .message.bot .avatar { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
        .bubble { max-width: 78%; padding: 14px 18px; background: white; border-radius: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); font-size: 14px; line-height: 1.7; color: #333; }
        .message.user .bubble { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
        .input-row { display: flex; gap: 12px; padding: 18px; background: white; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
        .input-row input { flex: 1; padding: 14px 18px; border: 2px solid #e8e8e8; border-radius: 30px; font-size: 14px; transition: border-color 0.3s; }
        .input-row input:focus { outline: none; border-color: #667eea; }
        .input-row button { padding: 14px 28px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border: none; border-radius: 30px; cursor: pointer; font-size: 14px; font-weight: 600; transition: transform 0.2s; }
        .input-row button:hover { transform: translateY(-2px); }

        /* Recommend */
        .recommend-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 18px; }
        .book-card { background: white; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 12px rgba(0,0,0,0.06); transition: all 0.3s; cursor: pointer; border: 1px solid #eee; }
        .book-card:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(0,0,0,0.1); }
        .book-card img { width: 100%; height: 140px; object-fit: cover; background: #f0f0f0; }
        .book-info { padding: 14px; }
        .book-info h4 { font-size: 14px; color: #333; margin-bottom: 5px; }
        .book-info p { font-size: 12px; color: #888; }
        .book-info .cat { display: inline-block; background: #e0e7ff; color: #667eea; padding: 3px 10px; border-radius: 10px; font-size: 11px; margin-top: 6px; }
        .rating { color: #f39c12; font-size: 12px; margin-top: 5px; }
        .recommend-section { margin-top: 20px; padding-top: 20px; border-top: 1px dashed #ddd; }
        .recommend-section h4 { color: #667eea; font-size: 15px; margin-bottom: 15px; }
        .mini-books { display: flex; gap: 15px; overflow-x: auto; padding-bottom: 10px; }
        .mini-book-card { flex-shrink: 0; width: 140px; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer; transition: transform 0.2s; }
        .mini-book-card:hover { transform: translateY(-3px); }
        .mini-book-card img { width: 100%; height: 90px; object-fit: cover; background: #f5f5f5; }
        .mini-book-info { padding: 10px; }
        .mini-book-info h5 { font-size: 12px; color: #333; margin-bottom: 3px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .mini-book-info p { font-size: 11px; color: #888; }
        .mini-summary { font-size: 11px; color: #666; line-height: 1.5; margin-top: 5px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

        /* 格式化样式 */
        .section-title { margin: 16px 0 12px 0; padding-bottom: 8px; border-bottom: 2px solid #667eea; font-size: 17px; font-weight: 600; color: #1f2937; }
        .list-item { padding: 6px 0 6px 20px; position: relative; line-height: 1.7; }
        .list-item::before { content: '•'; position: absolute; left: 0; color: #667eea; font-weight: bold; }
        .feature { padding: 10px 15px; background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%); border-left: 4px solid #f59e0b; border-radius: 0 8px 8px 0; margin: 12px 0; }
        .feature strong { color: #92400e; }
        .bubble p { margin: 10px 0; line-height: 1.7; }
        .bubble strong { color: #667eea; font-weight: 600; }

        /* Summary */
        .summary-input { display: flex; gap: 12px; margin-bottom: 20px; }
        .summary-input input { flex: 1; padding: 14px 18px; border: 2px solid #e8e8e8; border-radius: 10px; font-size: 14px; }
        .summary-input input:focus { outline: none; border-color: #667eea; }
        .summary-input button { padding: 14px 28px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border: none; border-radius: 10px; cursor: pointer; font-size: 14px; font-weight: 600; }
        .result-box { background: #f8f9ff; border-left: 4px solid #667eea; padding: 20px; border-radius: 8px; line-height: 1.8; color: #333; }
        .loading-text { text-align: center; color: #999; padding: 30px; }

        .quick-questions { margin-top: 12px; display: flex; flex-wrap: wrap; gap: 8px; }
        .quick-q { padding: 6px 14px; background: #f0f4ff; color: #667eea; border: none; border-radius: 16px; cursor: pointer; font-size: 12px; transition: all 0.2s; }
        .quick-q:hover { background: #667eea; color: white; }
    </style>
</head>
<body>
    <div class="unified-header">
        <h1>🤖 AI助手</h1>
        <div class="unified-nav">
            <a href="<%= request.getContextPath() %>/reader/home" >读者中心</a>
            <a href="<%= request.getContextPath() %>/book/list" >图书列表</a>
            <a href="<%= request.getContextPath() %>/reader/favorite" >我的收藏</a>
            <a href="<%= request.getContextPath() %>/reader/reservation" >预约管理</a>
            <a href="<%= request.getContextPath() %>/reader/review" >我的评论</a>
            <a href="<%= request.getContextPath() %>/reader/ai" class="active" style="background: rgba(34,197,94,0.8);">🤖 AI助手</a>
            <a href="<%= request.getContextPath() %>/reader/profile" >个人资料</a>
            <span class="user-info">欢迎，<%= reader.getName() %></span>
            <a href="<%= request.getContextPath() %>/logout" style="background: rgba(231,76,60,0.8);">退出登录</a>
        </div>
    </div>

    <div class="container">
        <div class="panel-wrapper">
            <div class="tab-bar">
                <div class="tab active" onclick="showTab('qa')">智能问答</div>
                <div class="tab" onclick="showTab('recommend')">图书推荐</div>
                <div class="tab" onclick="showTab('summary')">内容摘要</div>
                <div class="tab" onclick="showTab('hot')">热门排行</div>
            </div>
            <div class="content-area">
                <div id="tab-qa">
                    <div class="chat-area" id="chatArea">
                        <div class="message bot">
                            <div class="avatar">AI</div>
                            <div class="bubble">您好！我是图书馆智能助手。您可以咨询我关于借阅、还书、续借、推荐等问题。请问有什么可以帮您？</div>
                        </div>
                    </div>
                    <div class="input-row">
                        <input type="text" id="qaInput" placeholder="输入您的问题，如：如何借阅图书？" onkeypress="if(event.key==='Enter')sendQA()">
                        <button onclick="sendQA()">发送</button>
                    </div>
                    <div class="quick-questions">
                        <button class="quick-q" onclick="quickQuestion('如何借阅图书？')">如何借阅图书？</button>
                        <button class="quick-q" onclick="quickQuestion('借阅上限是多少？')">借阅上限是多少？</button>
                        <button class="quick-q" onclick="quickQuestion('如何续借？')">如何续借？</button>
                        <button class="quick-q" onclick="quickQuestion('如何收藏图书？')">如何收藏图书？</button>
                        <button class="quick-q" onclick="quickQuestion('预约图书规则？')">预约图书规则？</button>
                    </div>
                </div>

                <div id="tab-recommend" style="display:none;">
                    <div class="input-row" style="margin-bottom:20px;">
                        <input type="text" id="recInput" placeholder="输入场景关键词，如：备考考研、学习Python、Java进阶...">
                        <button onclick="getRecommend()">获取推荐</button>
                    </div>
                    <div id="recommendResult">
                        <div class="loading-text">点击上方「获取推荐」查看热门图书推荐</div>
                    </div>
                </div>

                <div id="tab-summary" style="display:none;">
                    <div class="summary-input">
                        <input type="text" id="bookTitleInput" placeholder="输入图书名称，如：Java编程思想">
                        <button onclick="getSummary()">生成摘要</button>
                    </div>
                    <div id="summaryResult"></div>
                </div>

                <div id="tab-hot" style="display:none;">
                    <div id="hotResult">
                        <div class="loading-text">正在加载热门图书...</div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script>
        var ctxPath = '<%= request.getContextPath() %>';
        function getCoverUrl(coverUrl) {
            if (coverUrl && coverUrl.length > 0) {
                if (coverUrl.indexOf('http') === 0) return coverUrl;
                if (coverUrl.charAt(0) === '/') return ctxPath + coverUrl;
                return ctxPath + '/' + coverUrl;
            }
            return 'https://picsum.photos/seed/default/200/280';
        }

        function showTab(tabId) {
            document.querySelectorAll('.tab').forEach(function(t) { t.classList.remove('active'); });
            event.target.classList.add('active');
            document.querySelectorAll('[id^="tab-"]').forEach(function(p) { p.style.display = 'none'; });
            document.getElementById('tab-' + tabId).style.display = 'block';
            if (tabId === 'hot') getHot();
        }

        function quickQuestion(q) {
            document.getElementById('qaInput').value = q;
            sendQA();
        }

        function sendQA() {
            var input = document.getElementById('qaInput');
            var question = input.value.trim();
            if (!question) return;
            var chatArea = document.getElementById('chatArea');
            chatArea.innerHTML += '<div class="message user"><div class="avatar">我</div><div class="bubble">' + escapeHtml(question) + '</div></div>';
            input.value = '';
            chatArea.scrollTop = chatArea.scrollHeight;

            var loadingDiv = document.createElement('div');
            loadingDiv.className = 'message bot';
            loadingDiv.innerHTML = '<div class="avatar">AI</div><div class="bubble">正在思考...</div>';
            chatArea.appendChild(loadingDiv);
            chatArea.scrollTop = chatArea.scrollHeight;

            fetch(ctxPath + '/reader/ai', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=qa&question=' + encodeURIComponent(question)
            }).then(function(res) { return res.json(); }).then(function(data) {
                loadingDiv.remove();
                var answer = data.answer || '抱歉，我暂时无法回答这个问题。';
                var recommendHtml = '';
                if (data.recommendations && data.recommendations.length > 0) {
                recommendHtml = '<div class="recommend-section"><h4>📚 相关图书推荐</h4><div class="mini-books">';
                for (var i = 0; i < data.recommendations.length; i++) {
                    var b = data.recommendations[i];
                    var cover = getCoverUrl(b.coverUrl);
                    var score = b.score ? Math.round(b.score * 100) : 80;
                    recommendHtml += '<div class="mini-book-card" onclick="viewBook(' + b.id + ')">' +
                        '<img src="' + cover + '" alt="封面">' +
                        '<div class="mini-book-info">' +
                        '<h5>' + escapeHtml(b.title) + '</h5>' +
                        '<p>' + escapeHtml(b.author || '') + '</p>';
                    if (b.reason) {
                        recommendHtml += '<div style="font-size:10px;color:#667eea;margin-top:4px;">推荐理由：' + escapeHtml(b.reason) + '</div>';
                    }
                    recommendHtml += '<div style="font-size:10px;color:#888;margin-top:4px;">匹配度：' + score + '%</div>' +
                        '</div></div>';
                }
                recommendHtml += '</div></div>';
            }
                chatArea.innerHTML += '<div class="message bot"><div class="avatar">AI</div><div class="bubble">' + formatAnswer(answer) + recommendHtml + '</div></div>';
                chatArea.scrollTop = chatArea.scrollHeight;
            }).catch(function(error) {
                loadingDiv.remove();
                chatArea.innerHTML += '<div class="message bot"><div class="avatar">AI</div><div class="bubble">网络错误，请稍后重试。</div></div>';
            });
        }

        function getRecommend() {
            var input = document.getElementById('recInput');
            var keyword = input.value.trim();
            var resultDiv = document.getElementById('recommendResult');
            resultDiv.innerHTML = '<div class="loading-text">正在为您推荐图书...</div>';

            fetch(ctxPath + '/reader/ai', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=recommend&keyword=' + encodeURIComponent(keyword)
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.books && data.books.length > 0) {
                    var html = '<div class="recommend-grid">';
                    for (var i = 0; i < data.books.length; i++) {
                        var b = data.books[i];
                        var cover = getCoverUrl(b.coverUrl);
                        html += '<div class="book-card" onclick="viewBook(' + b.id + ')">' +
                            '<img src="' + cover + '" alt="封面">' +
                            '<div class="book-info">' +
                            '<h4>' + escapeHtml(b.title) + '</h4>' +
                            '<p>作者：' + escapeHtml(b.author || '') + '</p>' +
                            '<div class="rating">' + renderStars(b.rating) + ' ' + b.rating + '分</div>' +
                            '<span class="cat">' + escapeHtml(b.category || '未分类') + '</span>' +
                            '</div></div>';
                    }
                    html += '</div>';
                    resultDiv.innerHTML = html;
                } else {
                    resultDiv.innerHTML = '<div class="loading-text">未找到相关推荐，您可以尝试其他关键词</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading-text">推荐服务暂时不可用</div>';
            });
        }

        function getSummary() {
            var title = document.getElementById('bookTitleInput').value.trim();
            if (!title) { alert('请输入图书名称'); return; }
            var resultDiv = document.getElementById('summaryResult');
            resultDiv.innerHTML = '<div class="loading-text">正在生成摘要...</div>';

            fetch(ctxPath + '/reader/ai', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=summary&bookTitle=' + encodeURIComponent(title)
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.summary) {
                    resultDiv.innerHTML = '<div class="result-box"><h3 style="color:#667eea;margin-bottom:10px;">📖 ' + escapeHtml(title) + ' 摘要</h3>' + escapeHtml(data.summary) + '</div>';
                } else {
                    resultDiv.innerHTML = '<div class="loading-text">未找到该图书的摘要信息</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading-text">服务暂时不可用</div>';
            });
        }

        function getHot() {
            var resultDiv = document.getElementById('hotResult');
            resultDiv.innerHTML = '<div class="loading-text">正在加载热门图书...</div>';

            fetch(ctxPath + '/reader/ai', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'action=hot'
            }).then(function(res) { return res.json(); }).then(function(data) {
                if (data.success && data.books && data.books.length > 0) {
                    var html = '<div class="recommend-grid">';
                    for (var i = 0; i < data.books.length; i++) {
                        var b = data.books[i];
                        var cover = getCoverUrl(b.coverUrl);
                        html += '<div class="book-card" onclick="viewBook(' + b.id + ')">' +
                            '<img src="' + cover + '" alt="封面">' +
                            '<div class="book-info">' +
                            '<h4>' + escapeHtml(b.title) + '</h4>' +
                            '<p>作者：' + escapeHtml(b.author || '') + '</p>' +
                            '<p>借阅次数：' + (b.borrowCount || 0) + ' 次</p>' +
                            '<span class="cat">' + escapeHtml(b.category || '未分类') + '</span>' +
                            '</div></div>';
                    }
                    html += '</div>';
                    resultDiv.innerHTML = html;
                } else {
                    resultDiv.innerHTML = '<div class="loading-text">暂无热门图书</div>';
                }
            }).catch(function(error) {
                resultDiv.innerHTML = '<div class="loading-text">加载失败</div>';
            });
        }

        function viewBook(id) {
            window.location.href = ctxPath + '/book/detail?id=' + id;
        }

        function renderStars(rating) {
            var r = Math.round(rating);
            var s = '';
            for (var i = 0; i < 5; i++) s += (i < r ? '★' : '☆');
            return s;
        }

        function escapeHtml(text) {
            if (!text) return '';
            var div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }

        function formatAnswer(text) {
            if (!text) return '';

            // 1. 移除Markdown符号（# * ` ~ ^ <> \ 等）
            text = text.replace(/[#*`~^<>\\]+/g, '');

            // 2. 清理异常字符（保留中文、英文、数字、常用标点）
            text = text.replace(/[^\u4e00-\u9fa5a-zA-Z0-9.,，。；;：:()（）《》""''、·\s!?？\-]/g, '');

            // 3. 统一中英文引号
            text = text.replace(/“|”/g, '"').replace(/‘|’/g, "'");

            // 4. 去除每行首尾空白
            text = text.replace(/^[\s\u3000]+|[\s\u3000]+$/gm, '');

            // 5. 标题转换（一、二、三...）
            text = text.replace(/^\s*一、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            text = text.replace(/^\s*二、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            text = text.replace(/^\s*三、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            text = text.replace(/^\s*四、\s*(.*)$/gm, '<div class="section-title">$1</div>');
            text = text.replace(/^\s*五、\s*(.*)$/gm, '<div class="section-title">$1</div>');

            // 6. 列表项转换
            text = text.replace(/^\s*\*\s*(.*)$/gm, '<div class="list-item">$1</div>');
            text = text.replace(/^\s*[-•●]\s*(.*)$/gm, '<div class="list-item">$1</div>');
            text = text.replace(/^\s*\d+\.\s*(.*)$/gm, '<div class="list-item">$1</div>');

            // 7. 重点内容转换（特点/推荐理由/亮点）
            text = text.replace(/特点[:：]\s*(.*)$/gm, '<div class="feature"><strong>特点：</strong>$1</div>');
            text = text.replace(/推荐理由[:：]\s*(.*)$/gm, '<div class="feature"><strong>推荐理由：</strong>$1</div>');
            text = text.replace(/亮点[:：]\s*(.*)$/gm, '<div class="feature"><strong>亮点：</strong>$1</div>');

            // 8. 加粗转换（**文字** → 文字）
            text = text.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');

            // 9. 换行转换
            text = text.replace(/\n/g, '<br>');

            return text;
        }
    </script>
</body>
</html>




