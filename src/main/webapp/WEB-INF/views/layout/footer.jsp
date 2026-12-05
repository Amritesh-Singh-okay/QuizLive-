<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String footerContextPath = request.getContextPath();
%>
    </main>

    <footer class="footer">
        <div class="container">
            <strong>QuizLive &copy; <%= java.time.Year.now().getValue() %></strong>
            <nav aria-label="Footer" class="footer-links">
                <a href="<%= footerContextPath %>/privacy.jsp">Privacy</a>
                <a href="<%= footerContextPath %>/terms.jsp">Terms</a>
                <a href="<%= footerContextPath %>/health">Service health</a>
                <a href="<%= footerContextPath %>/leaderboard.jsp">Leaderboard</a>
            </nav>
        </div>
    </footer>

    <script>
        (function() {
            var toggle = document.getElementById('nav-toggle');
            var menu = document.getElementById('nav-menu');
            if (toggle && menu) {
                toggle.addEventListener('click', function() {
                    toggle.setAttribute('aria-expanded', String(menu.classList.toggle('show')));
                });
            }

            window.showToast = function(type, message, duration) {
                duration = duration || 4000;
                var container = document.getElementById('toast-container');
                if (!container) return;

                var toast = document.createElement('div');
                toast.className = 'toast toast-' + (type || 'info');

                var iconSvg = '';
                if (type === 'success') {
                    iconSvg = '<svg width="18" height="18" viewBox="0 0 20 20" fill="none" stroke="#3B7354" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 10l3 3 7-7"/><circle cx="10" cy="10" r="9"/></svg>';
                } else if (type === 'error') {
                    iconSvg = '<svg width="18" height="18" viewBox="0 0 20 20" fill="none" stroke="#A3383B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="10" cy="10" r="9"/><line x1="10" y1="6" x2="10" y2="10"/><line x1="10" y1="14" x2="10.01" y2="14"/></svg>';
                } else if (type === 'warning') {
                    iconSvg = '<svg width="18" height="18" viewBox="0 0 20 20" fill="none" stroke="#B87333" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10 2L1 18h18L10 2z"/><line x1="10" y1="8" x2="10" y2="12"/><line x1="10" y1="15" x2="10.01" y2="15"/></svg>';
                } else {
                    iconSvg = '<svg width="18" height="18" viewBox="0 0 20 20" fill="none" stroke="#60527A" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="10" cy="10" r="9"/><line x1="10" y1="10" x2="10" y2="14"/><line x1="10" y1="6" x2="10.01" y2="6"/></svg>';
                }

                var iconSpan = document.createElement('span');
                iconSpan.style.display = 'inline-flex';
                iconSpan.style.alignItems = 'center';
                iconSpan.style.flexShrink = '0';
                iconSpan.innerHTML = iconSvg;

                var msgSpan = document.createElement('span');
                msgSpan.className = 'toast-message';
                msgSpan.textContent = message || '';

                var closeBtn = document.createElement('button');
                closeBtn.className = 'toast-close';
                closeBtn.innerHTML = '&times;';
                closeBtn.setAttribute('aria-label', 'Close toast');
                closeBtn.onclick = function() {
                    toast.classList.add('toast-hiding');
                    setTimeout(function() { toast.remove(); }, 300);
                };

                toast.appendChild(iconSpan);
                toast.appendChild(msgSpan);
                toast.appendChild(closeBtn);

                container.appendChild(toast);

                setTimeout(function() {
                    if (toast.parentElement) {
                        toast.classList.add('toast-hiding');
                        setTimeout(function() { toast.remove(); }, 300);
                    }
                }, duration);
            };
        })();
    </script>
</body>
</html>
