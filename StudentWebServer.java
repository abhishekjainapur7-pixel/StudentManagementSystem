import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.regex.*;

public class StudentWebServer {

    static StudentManager manager = new StudentManager();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        server.createContext("/api/students",
                StudentWebServer::handleStudents);

        server.createContext("/",
                StudentWebServer::handleWebsite);

        server.start();

        System.out.println("Website server started!");
        System.out.println("Open: http://localhost:8080");
    }

    // Handle student API requests
    static void handleStudents(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            if (method.equals("GET") && path.equals("/api/students")) {

                StringBuilder json = new StringBuilder("[");
                boolean first = true;

                for (Student s : manager.students) {

                    if (!first)
                        json.append(",");
                    first = false;

                    json.append("{")
                            .append("\"id\":").append(s.id).append(",")
                            .append("\"name\":\"").append(escape(s.name)).append("\",")
                            .append("\"age\":").append(s.age).append(",")
                            .append("\"course\":\"").append(escape(s.course)).append("\"")
                            .append("}");
                }

                json.append("]");
                send(exchange, 200, json.toString());
                return;
            }

            if (method.equals("POST") && path.equals("/api/students")) {

                String body = readBody(exchange);

                int id = getNumber(body, "id");
                int age = getNumber(body, "age");
                String name = getString(body, "name");
                String course = getString(body, "course");

                Student student = new Student(id, name, age, course);

                if (!student.isValid()) {
                    sendError(exchange, 400, "Invalid student details!");
                    return;
                }

                for (Student s : manager.students) {
                    if (s.id == id) {
                        sendError(exchange, 409, "Student ID already exists!");
                        return;
                    }
                }

                manager.addStudent(student);

                send(exchange, 201,
                        "{\"message\":\"Student added successfully!\"}");
                return;
            }

            if (path.startsWith("/api/students/")) {

                String idText = path.substring(
                        "/api/students/".length());

                int id = Integer.parseInt(idText);

                Student existing = null;

                for (Student s : manager.students) {
                    if (s.id == id) {
                        existing = s;
                        break;
                    }
                }

                if (existing == null) {
                    sendError(exchange, 404, "Student not found!");
                    return;
                }

                if (method.equals("PUT")) {

                    String body = readBody(exchange);

                    String name = getString(body, "name");
                    int age = getNumber(body, "age");
                    String course = getString(body, "course");

                    Student updated = new Student(id, name, age, course);

                    if (!updated.isValid()) {
                        sendError(exchange, 400, "Invalid student details!");
                        return;
                    }

                    manager.updateStudent(id, name, age, course);

                    send(exchange, 200,
                            "{\"message\":\"Student updated successfully!\"}");
                    return;
                }

                if (method.equals("DELETE")) {

                    manager.deleteStudent(id);

                    send(exchange, 200,
                            "{\"message\":\"Student deleted successfully!\"}");
                    return;
                }
            }

            sendError(exchange, 404, "API endpoint not found!");

        } catch (Exception e) {

            sendError(exchange, 400, "Invalid request: " + e.getMessage());
        }
    }

    // Serve HTML, CSS and JavaScript files
    static void handleWebsite(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }

        try {

            Path root = Paths.get("web").toAbsolutePath().normalize();

            String requested = exchange.getRequestURI().getPath();

            if (requested.equals("/")) {
                requested = "/index.html";
            }

            Path file = root.resolve(requested.substring(1)).normalize();

            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                sendError(exchange, 404, "Page not found!");
                return;
            }

            String type = "text/plain";

            if (requested.endsWith(".html")) {
                type = "text/html; charset=UTF-8";
            } else if (requested.endsWith(".css")) {
                type = "text/css; charset=UTF-8";
            } else if (requested.endsWith(".js")) {
                type = "application/javascript; charset=UTF-8";
            }

            exchange.getResponseHeaders().set(
                    "Content-Type", type);

            byte[] data = Files.readAllBytes(file);

            exchange.sendResponseHeaders(200, data.length);

            try (OutputStream out = exchange.getResponseBody()) {
                out.write(data);
            }

        } catch (Exception e) {
            sendError(exchange, 500, "Website loading error!");
        }
    }

    // Read request body
    static String readBody(HttpExchange exchange)
            throws IOException {

        return new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);
    }

    // Extract a string from JSON
    static String getString(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) +
                        "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException("Missing " + key);
        }

        return unescape(matcher.group(1));
    }

    // Extract a number from JSON
    static int getNumber(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) +
                        "\"\\s*:\\s*(-?\\d+)");

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException("Missing " + key);
        }

        return Integer.parseInt(matcher.group(1));
    }

    // Decode JSON string escapes
    static String unescape(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char c = value.charAt(i);

            if (c != '\\') {
                result.append(c);
                continue;
            }

            if (++i >= value.length()) {
                throw new IllegalArgumentException("Invalid JSON escape");
            }

            char next = value.charAt(i);

            switch (next) {
                case '"':
                    result.append('"');
                    break;
                case '\\':
                    result.append('\\');
                    break;
                case '/':
                    result.append('/');
                    break;
                case 'b':
                    result.append('\b');
                    break;
                case 'f':
                    result.append('\f');
                    break;
                case 'n':
                    result.append('\n');
                    break;
                case 'r':
                    result.append('\r');
                    break;
                case 't':
                    result.append('\t');
                    break;

                case 'u':
                    if (i + 4 >= value.length()) {
                        throw new IllegalArgumentException("Invalid Unicode escape");
                    }
                    result.append((char) Integer.parseInt(
                            value.substring(i + 1, i + 5), 16));
                    i += 4;
                    break;

                default:
                    throw new IllegalArgumentException("Invalid JSON escape");
            }
        }

        return result.toString();
    }

    // Escape text for JSON
    static String escape(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Send response
    static void send(HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(data);
        }
    }

    static void sendError(HttpExchange exchange, int status, String message)
            throws IOException {

        send(exchange, status,
                "{\"message\":\"" + escape(message) + "\"}");
    }
}