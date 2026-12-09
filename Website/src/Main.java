import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import manager.School;
import manager.View;
import model.Student;
import model.Teacher;
import model.User;
import java.util.ArrayList;
import model.Subject;

public class Main {
    private static School manager = new School();
    private static User loggedInUser = null;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/style.css", new CssHandler());
        server.createContext("/campus-background.png", new BackgroundHandler());

        server.createContext("/", new LoginHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/profile", new ProfileHandler());

        server.createContext("/student/dashboard", new StudentHandler("dashboard"));
        server.createContext("/student/profile", new ProfileHandler());
        server.createContext("/student/available", new StudentHandler("available"));
        server.createContext("/student/enroll", new StudentHandler("enroll"));
        server.createContext("/student/enrolled", new StudentHandler("enrolled"));
        server.createContext("/student/grades", new StudentHandler("grades"));
        server.createContext("/student/assignments", new StudentHandler("assignments"));

        server.createContext("/teacher/dashboard", new TeacherHandler("dashboard"));
        server.createContext("/teacher/profile", new ProfileHandler());
        server.createContext("/teacher/students", new TeacherHandler("students"));
        server.createContext("/teacher/update-subject", new TeacherHandler("update-subject"));
        server.createContext("/teacher/assignments", new TeacherHandler("assignments"));
        server.createContext("/teacher/grades", new TeacherHandler("grades"));

        server.setExecutor(null);
        server.start();
        System.out.println("====================================================");
        System.out.println("School Management System is running!");
        System.out.println("Open your browser and go to: http://localhost:8080");
        System.out.println("====================================================");
    }

    private static void sendHtml(HttpExchange exchange, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        String query = br.readLine();
        Map<String, String> formData = new HashMap<String, String>();

        if (query != null) {
            String[] pairs = query.split("&");
            for (int i = 0; i < pairs.length; i++) {
                String[] keyValue = pairs[i].split("=", 2);
                String key = URLDecoder.decode(keyValue[0], "UTF-8");
                String value = keyValue.length > 1 ? URLDecoder.decode(keyValue[1], "UTF-8") : "";
                formData.put(key, value);
            }
        }
        return formData;
    }

    static class CssHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File("FrontEnd/style.css");
            if (!file.exists()) {
                file = new File("../FrontEnd/style.css");
            }
            if (file.exists()) {
                byte[] bytes = new byte[(int) file.length()];
                FileInputStream fis = new FileInputStream(file);
                fis.read(bytes);
                fis.close();
                exchange.getResponseHeaders().set("Content-Type", "text/css");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        }
    }

    static class BackgroundHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File("FrontEnd/campus-background.png");
            if (!file.exists()) {
                file = new File("../FrontEnd/campus-background.png");
            }
            if (file.exists()) {
                byte[] bytes = Files.readAllBytes(file.toPath());
                exchange.getResponseHeaders().set("Content-Type", "image/png");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> form = parseFormData(exchange);
                String username = form.get("username");
                String password = form.get("password");

                User user = manager.login(username, password);
                if (user != null) {
                    loggedInUser = user;
                    if (user.getRole().equals("Student")) {
                        redirect(exchange, "/student/dashboard");
                    } else if (user.getRole().equals("Teacher")) {
                        redirect(exchange, "/teacher/dashboard");
                    }
                } else {
                    sendHtml(exchange, View.buildLoginPage("Invalid username or password.", true));
                }
            } else {
                sendHtml(exchange, View.buildLoginPage(null, false));
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> form = parseFormData(exchange);
                String fullName = form.get("fullName");
                String username = form.get("username");
                String password = form.get("password");
                String role = form.get("role");

                String result = manager.registerUser(fullName, username, password, role);
                if (result.equals("SUCCESS")) {
                    sendHtml(exchange, View.buildLoginPage("Account created! Please log in using your new credentials.", false));
                } else {
                    sendHtml(exchange, View.buildRegisterPage(result, true));
                }
            } else {
                sendHtml(exchange, View.buildRegisterPage(null, false));
            }
        }
    }

    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            loggedInUser = null;
            redirect(exchange, "/login");
        }
    }

    static class ProfileHandler implements HttpHandler {
        private static final int MAX_STATUS_LENGTH = 160;
        private static final int MAX_PICTURE_BYTES = 2 * 1024 * 1024;
        private static final String[] ALLOWED_IMAGE_TYPES = {
            "image/png", "image/jpeg", "image/gif"
        };

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser == null) {
                redirect(exchange, "/login");
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> form = parseFormData(exchange);
                String status = form.get("profileStatus");
                String pictureData = form.get("profilePictureData");

                if (status == null || status.trim().length() > MAX_STATUS_LENGTH) {
                    sendHtml(exchange, View.buildProfilePage(loggedInUser,
                            "Status must be 160 characters or fewer.", true));
                    return;
                }

                if (pictureData != null && !pictureData.isEmpty()
                        && !isValidProfilePicture(pictureData)) {
                    sendHtml(exchange, View.buildProfilePage(loggedInUser,
                            "Choose a valid PNG, JPEG, or GIF image smaller than 2 MB.", true));
                    return;
                }

                loggedInUser.setProfileStatus(status.trim());
                if (pictureData != null && !pictureData.isEmpty()) {
                    loggedInUser.setProfilePictureData(pictureData);
                }
                sendHtml(exchange, View.buildProfilePage(loggedInUser,
                        "Your profile has been updated.", false));
            } else {
                sendHtml(exchange, View.buildProfilePage(loggedInUser, null, false));
            }
        }

        private boolean isValidProfilePicture(String pictureData) {
            if (pictureData.length() > ((MAX_PICTURE_BYTES + 2) / 3) * 4 + 40) {
                return false;
            }

            for (int i = 0; i < ALLOWED_IMAGE_TYPES.length; i++) {
                String prefix = "data:" + ALLOWED_IMAGE_TYPES[i] + ";base64,";
                if (pictureData.startsWith(prefix)) {
                    try {
                        byte[] imageBytes = Base64.getDecoder().decode(
                                pictureData.substring(prefix.length()));
                        return imageBytes.length > 0 && imageBytes.length <= MAX_PICTURE_BYTES;
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                }
            }
            return false;
        }
    }

    static class StudentHandler implements HttpHandler {
        private String page;

        public StudentHandler(String page) {
            this.page = page;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser == null || !(loggedInUser instanceof Student)) {
                redirect(exchange, "/login");
                return;
            }

            Student student = (Student) loggedInUser;

            if (page.equals("dashboard")) {
                sendHtml(exchange, View.buildStudentDashboard(student, manager));
            } else if (page.equals("available")) {
                sendHtml(exchange, View.buildAvailableSubjectsPage(student, manager));
            } else if (page.equals("enroll")) {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String subjectCode = form.get("subjectCode");
                    boolean success = manager.enrollStudent(student.getUserId(), subjectCode);
                    if (success) {
                        sendHtml(exchange, View.buildEnrollmentPage(student, manager, "Successfully enrolled in " + subjectCode + "!", false));
                    } else {
                        sendHtml(exchange, View.buildEnrollmentPage(student, manager, "Enrollment failed or already enrolled.", true));
                    }
                } else {
                    sendHtml(exchange, View.buildEnrollmentPage(student, manager, null, false));
                }
            } else if (page.equals("enrolled")) {
                sendHtml(exchange, View.buildEnrolledSubjectsPage(student, manager));
            } else if (page.equals("grades")) {
                sendHtml(exchange, View.buildStudentGradesPage(student, manager));
            } else if (page.equals("assignments")) {
                sendHtml(exchange, View.buildStudentAssignmentsPage(student, manager));
            }
        }
    }

    static class TeacherHandler implements HttpHandler {
        private String page;

        public TeacherHandler(String page) {
            this.page = page;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser == null || !(loggedInUser instanceof Teacher)) {
                redirect(exchange, "/login");
                return;
            }

            Teacher teacher = (Teacher) loggedInUser;

            if (page.equals("dashboard")) {
                sendHtml(exchange, View.buildTeacherDashboard(teacher, manager));
            } else if (page.equals("students")) {
                sendHtml(exchange, View.buildTeacherStudentsPage(teacher, manager, null, false));
            } else if (page.equals("update-subject") && "POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> form = parseFormData(exchange);
                String subjectCode = form.get("subjectCode");
                String schedule = form.get("schedule");
                boolean updated = manager.updateSubjectSchedule(teacher.getUserId(), subjectCode, schedule);
                if (updated) {
                    sendHtml(exchange, View.buildTeacherStudentsPage(teacher, manager, "Updated schedule for " + subjectCode + ".", false));
                } else {
                    sendHtml(exchange, View.buildTeacherStudentsPage(teacher, manager, "Unable to update subject.", true));
                }
            } else if (page.equals("assignments")) {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String subjectCode = form.get("subjectCode");
                    String title = form.get("title");
                    String description = form.get("description");
                    String dueDate = form.get("dueDate");
                    manager.addAssignment(subjectCode, teacher.getUserId(), title, description, dueDate);
                    sendHtml(exchange, View.buildTeacherAssignmentsPage(teacher, manager, "Assignment added successfully!", false));
                } else {
                    sendHtml(exchange, View.buildTeacherAssignmentsPage(teacher, manager, null, false));
                }
            } else if (page.equals("grades")) {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String combined = form.get("studentSubject");
                    String[] parts = combined.split("\\|");
                    String studentId = parts[0];
                    String subjectCode = parts[1];
                    double score = Double.parseDouble(form.get("score"));

                    boolean allowed = false;
                    ArrayList<Subject> allowedSubjects = manager.getSubjectsByTeacher(teacher.getUserId());
                    for (int i = 0; i < allowedSubjects.size(); i++) {
                        if (allowedSubjects.get(i).getSubjectCode().equals(subjectCode)) {
                            allowed = true;
                            break;
                        }
                    }

                    if (allowed) {
                        manager.saveOrUpdateGrade(studentId, subjectCode, score);
                        sendHtml(exchange, View.buildTeacherGradesPage(teacher, manager, "Grade saved for " + studentId + " in " + subjectCode + ".", false));
                    } else {
                        sendHtml(exchange, View.buildTeacherGradesPage(teacher, manager, "Access denied for this subject.", true));
                    }
                } else {
                    sendHtml(exchange, View.buildTeacherGradesPage(teacher, manager, null, false));
                }
            }
        }
    }
}