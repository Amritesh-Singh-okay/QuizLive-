<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.quizlive.model.AppUser" %>
<%
    String context = request.getContextPath();
    AppUser user = (AppUser) session.getAttribute("user");
    request.setAttribute("pageTitle", "The quiz room | QuizLive");
    request.setAttribute("activeNav", "home");
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container home" data-context="<%= context %>">
    <section class="quiz-room" aria-labelledby="room-title">
        <div class="room-intro">
            <h1 id="room-title">The quiz<br><em>room.</em></h1>
            <p>Join a timed assessment, follow the live standings, or warm up with three practice questions.</p>
            <div class="room-actions">
                <% if (user == null) { %>
                    <a class="room-primary" href="#catalog">Browse quizzes <span aria-hidden="true">&darr;</span></a>
                    <a class="room-link" href="<%= context %>/login.jsp#demo-profiles">Try a demo account</a>
                <% } else { %>
                    <a class="room-primary" href="<%= context %><%= user.getDashboardUrl() %>">Open dashboard <span aria-hidden="true">&rarr;</span></a>
                    <a class="room-link" href="#catalog">Browse quizzes</a>
                <% } %>
            </div>
        </div>
        <section class="practice-sheet" aria-labelledby="practice-label">
            <div class="practice-head">
                <h2 id="practice-label">Practice round</h2>
                <span id="practice-count"></span>
            </div>
            <div class="practice-body">
                <p class="practice-topic" id="practice-topic"></p>
                <h3 id="practice-prompt" tabindex="-1">Loading the round&hellip;</h3>
                <div id="practice-options" role="group" aria-labelledby="practice-prompt"></div>
                <p id="practice-feedback" role="status"></p>
                <button id="practice-action" class="btn btn-primary" type="button" hidden></button>
                <noscript>Enable JavaScript to play the practice round.</noscript>
            </div>
        </section>
    </section>

    <section id="catalog" aria-labelledby="catalog-title">
        <div class="catalog-heading">
            <h2 id="catalog-title">Quiz catalog</h2>
            <a href="<%= context %>/leaderboard.jsp">Live standings <span aria-hidden="true">&nearr;</span></a>
        </div>
        <p id="catalog-state" role="status">Loading available quizzes&hellip;</p>
        <button id="catalog-retry" class="btn btn-outline" type="button" hidden>Reload catalog</button>
        <div class="catalog-grid" id="home-quizzes-grid"></div>
        <template id="catalog-card">
            <article class="catalog-card">
                <div class="catalog-art" aria-hidden="true"><i></i></div>
                <div class="catalog-detail">
                    <p class="catalog-meta"></p>
                    <h3></h3>
                    <p class="catalog-description"></p>
                    <div class="catalog-links">
                        <a class="btn btn-primary catalog-join">Open quiz</a>
                        <a class="catalog-board">Leaderboard <span aria-hidden="true">&nearr;</span></a>
                    </div>
                </div>
            </article>
        </template>
    </section>
</div>

<script defer src="<%= context %>/js/home.js"></script>
<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
