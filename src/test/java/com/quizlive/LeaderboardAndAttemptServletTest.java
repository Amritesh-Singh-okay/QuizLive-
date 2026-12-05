package com.quizlive;

import com.quizlive.dao.AttemptDao;
import com.quizlive.model.AppUser;
import com.quizlive.model.Attempt;
import com.quizlive.model.LeaderboardEntry;
import com.quizlive.model.enums.Role;
import com.quizlive.service.LeaderboardService;
import com.quizlive.servlet.AttemptServlet;
import com.quizlive.servlet.LeaderboardServlet;
import com.quizlive.util.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardAndAttemptServletTest {

    private LeaderboardServlet leaderboardServlet;
    private AttemptServlet attemptServlet;
    private LeaderboardService leaderboardService;
    private AttemptDao attemptDao;

    @BeforeEach
    void setUp() {
        this.leaderboardService = new LeaderboardService() {
            @Override
            public List<LeaderboardEntry> getLeaderboard(int quizId) throws SQLException {
                List<LeaderboardEntry> list = new ArrayList<>();
                list.add(new LeaderboardEntry(1, 10, 1, "Alice", 40, 40, 100.0, 30, "00:30", 0, null));
                return list;
            }
        };

        this.attemptDao = new AttemptDao() {
            @Override
            public Attempt startAttempt(int quizId, int userId) {
                return null;
            }

            @Override
            public Attempt findById(int attemptId) {
                return null;
            }

            @Override
            public Attempt findByQuizAndUser(int quizId, int userId) {
                return null;
            }

            @Override
            public boolean submitAttempt(Attempt attempt, List<com.quizlive.model.AttemptAnswer> answers) {
                return false;
            }

            @Override
            public boolean incrementTabSwitches(int attemptId) {
                return false;
            }

            @Override
            public List<Attempt> getLeaderboard(int quizId) {
                return List.of();
            }

            @Override
            public List<Attempt> listByUser(int userId) {
                Attempt a = new Attempt();
                a.setId(101);
                a.setScore(3);
                a.setMaxScore(4);
                a.setQuizTitle("Core Java");
                a.setStatus(com.quizlive.model.enums.AttemptStatus.SUBMITTED);
                a.setStartedAt(new Timestamp(10_000));
                a.setSubmittedAt(new Timestamp(75_000));
                a.setUserId(userId);
                a.setQuizId(1);
                return List.of(a);
            }

            @Override
            public List<Attempt> listByQuiz(int quizId) {
                Attempt a = new Attempt();
                a.setId(102);
                a.setQuizId(quizId);
                return List.of(a);
            }

            @Override
            public List<Attempt> listByCreator(int creatorId) {
                Attempt a = new Attempt();
                a.setId(103);
                a.setQuizId(1);
                return List.of(a);
            }
        };

        this.leaderboardServlet = new LeaderboardServlet(leaderboardService);
        this.attemptServlet = new AttemptServlet(attemptDao);
    }

    @Test
    void testLeaderboardSuccess() throws Exception {
        ServletExchange ctx = new ServletExchange();
        ctx.parameters.put("quizId", new String[]{"1"});

        leaderboardServlet.service(ctx.request, ctx.response);

        assertEquals(200, ctx.status);
        Map<?, ?> body = JsonUtil.fromJson(ctx.getResponseBody(), Map.class);
        assertTrue((Boolean) body.get("success"));
        List<?> data = (List<?>) body.get("data");
        assertNotNull(data);
        assertEquals(1, data.size());
    }

    @Test
    void testLeaderboardMissingQuizId() throws Exception {
        ServletExchange ctx = new ServletExchange();

        leaderboardServlet.service(ctx.request, ctx.response);

        assertEquals(400, ctx.status);
        Map<?, ?> body = JsonUtil.fromJson(ctx.getResponseBody(), Map.class);
        assertFalse((Boolean) body.get("success"));
    }

    @Test
    void testAttemptServletUnauthenticated() throws Exception {
        ServletExchange ctx = new ServletExchange();

        attemptServlet.service(ctx.request, ctx.response);

        assertEquals(401, ctx.status);
    }

    @Test
    void testAttemptServletListUserAttempts() throws Exception {
        ServletExchange ctx = new ServletExchange();
        AppUser student = AppUser.create(5, "Student", "student@quizlive.com", "h", "s", Role.PARTICIPANT, null);
        ctx.attributes.put("user", student);

        attemptServlet.service(ctx.request, ctx.response);

        assertEquals(200, ctx.status);
        Map<?, ?> body = JsonUtil.fromJson(ctx.getResponseBody(), Map.class);
        assertTrue((Boolean) body.get("success"));
        List<?> data = (List<?>) body.get("data");
        assertEquals(1, data.size());
        Map<?, ?> row = (Map<?, ?>) data.get(0);
        assertEquals("Core Java", row.get("quizTitle"));
        assertEquals(75.0, row.get("percentage"));
        assertEquals(65.0, row.get("durationSeconds"));
        assertEquals("1m 5s", row.get("formattedDuration"));
        assertEquals(3.0, row.get("score"));
    }

    @Test
    void testAttemptServletListQuizAttemptsForbiddenForParticipant() throws Exception {
        ServletExchange ctx = new ServletExchange();
        AppUser student = AppUser.create(5, "Student", "student@quizlive.com", "h", "s", Role.PARTICIPANT, null);
        ctx.attributes.put("user", student);
        ctx.parameters.put("quizId", new String[]{"1"});

        attemptServlet.service(ctx.request, ctx.response);

        assertEquals(403, ctx.status);
    }

    @Test
    void testAttemptServletListQuizAttemptsAllowedForCreator() throws Exception {
        ServletExchange ctx = new ServletExchange();
        AppUser creator = AppUser.create(2, "Creator", "creator@quizlive.com", "h", "s", Role.CREATOR, null);
        ctx.attributes.put("user", creator);
        ctx.parameters.put("quizId", new String[]{"1"});

        attemptServlet.service(ctx.request, ctx.response);

        assertEquals(200, ctx.status);
        Map<?, ?> body = JsonUtil.fromJson(ctx.getResponseBody(), Map.class);
        assertTrue((Boolean) body.get("success"));
        List<?> data = (List<?>) body.get("data");
        assertEquals(1, data.size());
    }

    @Test
    void testAttemptServletListCreatorSubmissions() throws Exception {
        ServletExchange ctx = new ServletExchange();
        AppUser creator = AppUser.create(2, "Creator", "creator@quizlive.com", "h", "s", Role.CREATOR, null);
        ctx.attributes.put("user", creator);

        attemptServlet.service(ctx.request, ctx.response);

        assertEquals(200, ctx.status);
        Map<?, ?> body = JsonUtil.fromJson(ctx.getResponseBody(), Map.class);
        assertTrue((Boolean) body.get("success"));
        List<?> data = (List<?>) body.get("data");
        assertEquals(1, data.size());
    }
}
