package com.quizlive;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.quizlive.filter.AuthFilter;
import com.quizlive.servlet.PracticeServlet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PracticeServletTest {

    @Test
    void guestsCanReadPromptsWithoutTheAnswerKey() throws Exception {
        ServletExchange exchange = call("GET", null, null);
        assertEquals(200, exchange.status);
        var prompts = body(exchange).getAsJsonArray("data");
        assertEquals(3, prompts.size());
        for (var element : prompts) {
            var prompt = element.getAsJsonObject();
            assertEquals(4, prompt.getAsJsonArray("options").size());
            assertFalse(prompt.has("answer"));
            assertFalse(prompt.has("explanation"));
        }
    }

    @Test
    void correctAndIncorrectAnswersGetExplanations() throws Exception {
        ServletExchange correct = call("POST", "collections", "B");
        assertEquals(200, correct.status);
        var feedback = body(correct).getAsJsonObject("data");
        assertTrue(feedback.get("correct").getAsBoolean());
        assertFalse(feedback.get("explanation").getAsString().isBlank());

        ServletExchange incorrect = call("POST", "collections", "A");
        assertEquals(200, incorrect.status);
        var correction = body(incorrect).getAsJsonObject("data");
        assertFalse(correction.get("correct").getAsBoolean());
        assertEquals("B", correction.get("answer").getAsString());
    }

    @Test
    void invalidInputAndUnknownQuestionsReturnDistinctErrors() throws Exception {
        assertEquals(400, call("POST", null, "A").status);
        assertEquals(400, call("POST", "collections", null).status);
        assertEquals(400, call("POST", "collections", "AB").status);
        assertEquals(404, call("POST", "unknown", "B").status);
    }

    private static ServletExchange call(String method, String id, String choice) throws Exception {
        ServletExchange exchange = new ServletExchange();
        exchange.path = "/api/practice";
        exchange.method = method;
        if (id != null) exchange.parameters.put("id", new String[]{id});
        if (choice != null) exchange.parameters.put("choice", new String[]{choice});
        new AuthFilter().doFilter(exchange.request, exchange.response, new PracticeServlet()::service);
        return exchange;
    }

    private static JsonObject body(ServletExchange exchange) {
        return JsonParser.parseString(exchange.getResponseBody()).getAsJsonObject();
    }
}
