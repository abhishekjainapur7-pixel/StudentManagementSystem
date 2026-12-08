import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StudentWebServer {

    private static final int PORT = 8080;
    private static final StudentManager manager = new StudentManager();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0);

        server.createContext("/api/students", StudentWebServer::handleStudents);
        server.createContext("/", StudentWebServer::handleFiles);

        server.setExecutor(null);
        server.start();

        System.out.println("================================");
        System.out.println(" StudentHub Server Started!");
        System.out.println(" http://localhost:8080/");
        System.out.println("================================");
    }

    // STUDENT API
    private static void handleStudents(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            // GET ALL STUDENTS
            if (path.equals("/api/students") && method.equals("GET")) {

                send(exchange, 200, getStudentsJSON());
                return;
            }

            // ADD STUDENT
            if (path.equals("/api/students") && method.equals("POST")) {

                Student student = parseStudent(readBody(exchange));

                if (!student.isValid()) {
                    send(exchange, 400, "Invalid student details");
                    return;
                }

                if (manager.searchStudent(student.getId()) != null) {
                    send(exchange, 409, "Student ID already exists");
                    return;
                }

                manager.addStudent(student);

                send(exchange, 201, "Student added successfully");
                return;
            }

            // UPDATE OR DELETE STUDENT
            if (path.startsWith("/api/students/")) {

                String idText = path.substring(
                        "/api/students/".length());

                int id;

                try {
                    id = Integer.parseInt(idText);
                } catch (NumberFormatException e) {
                    send(exchange, 400, "Invalid student ID");
                    return;
                }

                if (id <= 0) {
                    send(exchange, 400, "Invalid student ID");
                    return;
                }

                // UPDATE STUDENT
                if (method.equals("PUT")) {

                    Student updatedStudent = parseStudent(
                            readBody(exchange));

                    if (!updatedStudent.isValid()
                            || updatedStudent.getId() != id) {

                        send(exchange, 400, "Invalid student details");
                        return;
                    }

                    boolean updated = manager.updateStudent(
                            id, updatedStudent);

                    if (!updated) {
                        send(exchange, 404, "Student not found");
                        return;
                    }

                    send(exchange, 200, "Student updated successfully");
                    return;
                }

                // DELETE STUDENT
                if (method.equals("DELETE")) {

                    boolean deleted = manager.deleteStudent(id);

                    if (!deleted) {
                        send(exchange, 404, "Student not found");
                        return;
                    }

                    send(exchange, 200, "Student deleted successfully");
                    return;
                }
            }

            send(exchange, 405, "Method not allowed");

        } catch (Exception e) {

            e.printStackTrace();

            send(exchange, 400, "Request error: " + e.getMessage());
        }
    }

    // CONVERT STUDENTS TO JSON
    private static String getStudentsJSON() {

        List<Student> students = manager.getStudents();

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < students.size(); i++) {

            Student student = students.get(i);

            json.append("{")
                    .append("\"id\":").append(student.getId()).append(",")
                    .append("\"name\":\"")
                    .append(escapeJSON(student.getName())).append("\",")
                    .append("\"age\":").append(student.getAge()).append(",")
                    .append("\"course\":\"")
                    .append(escapeJSON(student.getCourse())).append("\"")
                    .append("}");

            if (i < students.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        return json.toString();
    }

    // PARSE STUDENT JSON
    private static Student parseStudent(String json) {

        int id = Integer.parseInt(getJSONValue(json, "id"));
        String name = getJSONValue(json, "name");
        int age = Integer.parseInt(getJSONValue(json, "age"));
        String course = getJSONValue(json, "course");

        return new Student(id, name, age, course);
    }

    // GET JSON FIELD
    private static String getJSONValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                        + "\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(-?\\d+))");

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException(
                    "Missing field: " + key);
        }

        String value = matcher.group(1) != null
                ? matcher.group(1)
                : matcher.group(2);

        return matcher.group(1) != null
                ? unescapeJSON(value)
                : value;
    }

    // READ REQUEST BODY
    private static String readBody(HttpExchange exchange)
            throws IOException {

        try (InputStream input = exchange.getRequestBody()) {

            return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8);
        }
    }

    // ESCAPE JSON CHARACTERS
    private static String escapeJSON(String value) {

        StringBuilder result = new StringBuilder();

        for (char ch : value.toCharArray()) {

            switch (ch) {
                case '"':
                    result.append("\\\"");
                    break;
                case '\\':
                    result.append("\\\\");
                    break;
                case '\b':
                    result.append("\\b");
                    break;
                case '\f':
                    result.append("\\f");
                    break;
                case '\n':
                    result.append("\\n");
                    break;
                case '\r':
                    result.append("\\r");
                    break;
                case '\t':
                    result.append("\\t");
                    break;

                default:
                    if (ch < 0x20) {
                        result.append(String.format("\\u%04x", (int) ch));
                    } else {
                        result.append(ch);
                    }
            }
        }

        return result.toString();
    }

    // UNESCAPE JSON CHARACTERS
    private static String unescapeJSON(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char ch = value.charAt(i);

            if (ch == '\\' && i + 1 < value.length()) {

                char next = value.charAt(++i);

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
                            throw new IllegalArgumentException(
                                    "Invalid Unicode escape");
                        }

                        String hex = value.substring(i + 1, i + 5);
                        result.append((char) Integer.parseInt(hex, 16));
                        i += 4;
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Invalid JSON escape");
                }

            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    // SERVE WEBSITE FILES
    private static void handleFiles(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405, "Method not allowed");
            return;
        }

        String requestedPath = URLDecoder.decode(
                exchange.getRequestURI().getRawPath(),
                StandardCharsets.UTF_8);

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path webRoot = Paths.get("web")
                .toAbsolutePath()
                .normalize();

        Path file = webRoot.resolve(
                requestedPath.substring(1)).normalize();

        if (!file.startsWith(webRoot)
                || !Files.exists(file)
                || Files.isDirectory(file)) {

            send(exchange, 404, "File not found");
            return;
        }

        String fileName = file.getFileName().toString();
        String contentType = "application/octet-stream";

        if (fileName.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (fileName.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (fileName.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        byte[] data = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType);

        exchange.sendResponseHeaders(200, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    // SEND RESPONSE
    private static void send(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
