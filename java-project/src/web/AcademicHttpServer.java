package com.university.cgpa.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.university.cgpa.exception.InvalidAcademicDataException;
import com.university.cgpa.model.Student;
import com.university.cgpa.scholarship.AdmissionWaiverTier;
import com.university.cgpa.service.StudentManagementService;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java Backend HTTP Server serving Pure HTML & CSS Frontend.
 * Uses only JDK standard library (com.sun.net.httpserver.HttpServer)
 * and demonstrates try / catch / finally exception handling.
 */
public class AcademicHttpServer {
    private static final int PORT = 8080;
    private final StudentManagementService service = new StudentManagementService();

    public static void main(String[] args) throws IOException {
        new AcademicHttpServer().start();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", exchange -> handleDashboard(exchange, null, null));
        server.createContext("/styles.css", this::handleStylesheet);
        server.createContext("/register-student", this::handleRegisterStudent);
        server.createContext("/add-course", this::handleAddCourse);

        server.setExecutor(null);
        server.start();
        System.out.println("Academic Ledger Java Server running at http://localhost:" + PORT);
    }

    private void handleDashboard(HttpExchange exchange, String error, String success) throws IOException {
        Map<String, String> query = parseFormEncoded(exchange.getRequestURI().getRawQuery());
        List<Student> students = service.getAllStudents();
        Student active = students.isEmpty() ? null : students.get(0);

        String requestedId = query.get("studentId");
        if (requestedId != null && !requestedId.isEmpty()) {
            try {
                active = service.findById(requestedId);
            } catch (InvalidAcademicDataException ex) {
                error = ex.getMessage();
            } finally {
                // Request lookup complete
            }
        }

        String html = PureHtmlRenderer.renderDashboard(students, active, error, success);
        sendResponse(exchange, 200, "text/html; charset=UTF-8", html.getBytes(StandardCharsets.UTF_8));
    }

    private void handleRegisterStudent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirect(exchange, "/");
            return;
        }
        String body = readBody(exchange.getRequestBody());
        Map<String, String> form = parseFormEncoded(body);
        try {
            AdmissionWaiverTier tier = AdmissionWaiverTier.valueOf(form.getOrDefault("tier", "BELOW_475"));
            Student created = service.registerStudent(
                form.get("studentId"),
                form.get("studentName"),
                tier
            );
            redirect(exchange, "/?studentId=" + created.getStudentId());
        } catch (InvalidAcademicDataException | IllegalArgumentException ex) {
            handleDashboard(exchange, ex.getMessage(), null);
        } finally {
            // Form request cleaned up
        }
    }

    private void handleAddCourse(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirect(exchange, "/");
            return;
        }
        String body = readBody(exchange.getRequestBody());
        Map<String, String> form = parseFormEncoded(body);
        String studentId = form.getOrDefault("studentId", "");
        try {
            int semNum = Integer.parseInt(form.getOrDefault("semesterNumber", "1"));
            service.addCourseToStudentSemester(
                studentId,
                semNum,
                form.getOrDefault("termLabel", "Semester " + semNum),
                form.get("courseType"),
                form.get("courseCode"),
                form.get("courseTitle"),
                form.get("gradePoint")
            );
            redirect(exchange, "/?studentId=" + studentId);
        } catch (InvalidAcademicDataException | NumberFormatException ex) {
            handleDashboard(exchange, ex.getMessage(), null);
        } finally {
            // Course transaction finished
        }
    }

    private void handleStylesheet(HttpExchange exchange) throws IOException {
        Path cssPath = Paths.get("web", "styles.css");
        byte[] bytes = Files.exists(cssPath)
            ? Files.readAllBytes(cssPath)
            : "body { font-family: sans-serif; }".getBytes(StandardCharsets.UTF_8);
        sendResponse(exchange, 200, "text/css; charset=UTF-8", bytes);
    }

    private static String readBody(InputStream is) throws IOException {
        try {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } finally {
            is.close();
        }
    }

    private static Map<String, String> parseFormEncoded(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, byte[] data)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        } finally {
            exchange.close();
        }
    }
}
