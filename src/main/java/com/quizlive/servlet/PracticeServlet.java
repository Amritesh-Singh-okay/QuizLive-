package com.quizlive.servlet;

import com.quizlive.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/practice")
public class PracticeServlet extends HttpServlet {

    // Only the prompt crosses the wire before a learner submits a choice.
    private record Prompt(String id, String topic, String text, List<String> options) {}
    private record Exercise(Prompt prompt, String answer, String explanation) {}
    private record Feedback(boolean correct, String answer, String explanation) {}

    private static final List<Exercise> ROUND = List.of(
            new Exercise(new Prompt("collections", "Data structures",
                    "Which collection removes the most recently added item first?",
                    List.of("Queue", "Stack", "Hash set", "Priority queue")), "B",
                    "A stack uses last in, first out. Its pop operation removes the item most recently pushed."),
            new Exercise(new Prompt("dispatch", "Java servlets",
                    "Which method handles an HTTP POST in a Jakarta HttpServlet?",
                    List.of("doGet", "init", "doPost", "destroy")), "C",
                    "HttpServlet dispatches POST requests to doPost. QuizLive uses it to check your answer."),
            new Exercise(new Prompt("joins", "Databases",
                    "Which join keeps every row from the left table, even without a match?",
                    List.of("Inner join", "Cross join", "Right join", "Left join")), "D",
                    "A left join keeps each left-hand row and fills missing right-hand columns with NULL.")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonUtil.sendSuccess(response, ROUND.stream().map(Exercise::prompt).toList());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String choice = request.getParameter("choice");
        if (id == null || id.isBlank() || choice == null || !choice.matches("[A-D]")) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Send a question ID and a choice from A to D.");
            return;
        }

        for (Exercise exercise : ROUND) {
            if (exercise.prompt().id().equals(id)) {
                JsonUtil.sendSuccess(response, new Feedback(exercise.answer().equals(choice),
                        exercise.answer(), exercise.explanation()));
                return;
            }
        }
        JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Practice question not found.");
    }
}
