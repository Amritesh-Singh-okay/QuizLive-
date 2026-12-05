package com.quizlive;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

final class ServletExchange {
    String method = "GET";
    String path = "/api/attempts";
    final Map<String, String[]> parameters = new HashMap<>();
    int status = 200;
    private final StringWriter responseWriter = new StringWriter();
    final Map<String, Object> attributes = new HashMap<>();

    final HttpServletRequest request;
    final HttpServletResponse response;
    final HttpSession session;

    ServletExchange() {
        this.session = (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, m, args) -> switch (m.getName()) {
                    case "getAttribute" -> attributes.get((String) args[0]);
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    default -> null;
                }
        );

        this.request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, m, args) -> switch (m.getName()) {
                    case "getMethod" -> method;
                    case "getContextPath" -> "/quizlive";
                    case "getRequestURI" -> "/quizlive" + path;
                    case "getParameter" -> {
                        String[] vals = parameters.get((String) args[0]);
                        yield (vals != null && vals.length > 0) ? vals[0] : null;
                    }
                    case "getParameterMap" -> parameters;
                    case "getSession" -> attributes.isEmpty() && args.length > 0 && Boolean.FALSE.equals(args[0]) ? null : session;
                    default -> null;
                }
        );

        this.response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, m, args) -> switch (m.getName()) {
                    case "setStatus" -> {
                        status = (int) args[0];
                        yield null;
                    }
                    case "getStatus" -> status;
                    case "getWriter" -> new PrintWriter(responseWriter);
                    default -> null;
                }
        );
    }

    String getResponseBody() {
        return responseWriter.toString();
    }
}
