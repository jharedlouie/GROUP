package manager;

import java.util.ArrayList;
import model.Assignment;
import model.Grade;
import model.Student;
import model.Subject;
import model.Teacher;
import model.User;

public class View {

    private static String getActiveNavigationHref(String title, User user) {
        if (user.getRole().equals("Student")) {
            if (title.equals("Student Dashboard")) return "/student/dashboard";
            if (title.equals("Available Subjects")) return "/student/available";
            if (title.equals("Enroll Subject")) return "/student/enroll";
            if (title.equals("Enrolled Subjects")) return "/student/enrolled";
            if (title.equals("My Grades")) return "/student/grades";
            if (title.equals("My Assignments")) return "/student/assignments";
            if (title.equals("My Profile")) return "/student/profile";
        } else if (user.getRole().equals("Teacher")) {
            if (title.equals("Teacher Dashboard")) return "/teacher/dashboard";
            if (title.equals("Student Management")) return "/teacher/students";
            if (title.equals("Manage Assignments")) return "/teacher/assignments";
            if (title.equals("Manage Grades")) return "/teacher/grades";
            if (title.equals("My Profile")) return "/teacher/profile";
        }
        return "";
    }

    private static String activeClass(String title, User user, String href) {
        return getActiveNavigationHref(title, user).equals(href) ? " active" : "";
    }

    private static String wrapPage(String title, User currentUser, String content, String message, boolean isError) {
        String html = "";
        html += "<!DOCTYPE html><html><head>";
        html += "<meta charset='UTF-8'>";
        html += "<title>" + title + "</title>";
        html += "<link rel='stylesheet' href='/style.css'>";
        html += "</head><body" + (currentUser == null ? " class='auth-page'" : "") + ">";

        if (currentUser != null) {
            html += "<div class='navbar'>";
            if (currentUser.getRole().equals("Student")) {
                html += "<a class='" + activeClass(title, currentUser, "/student/dashboard").trim()
                        + "' href='/student/dashboard'>Dashboard</a>";
                html += "<a class='" + activeClass(title, currentUser, "/student/available").trim()
                        + "' href='/student/available'>Available Subjects</a>";
                html += "<a class='" + activeClass(title, currentUser, "/student/enroll").trim()
                        + "' href='/student/enroll'>Enroll Subject</a>";
                html += "<a class='" + activeClass(title, currentUser, "/student/enrolled").trim()
                        + "' href='/student/enrolled'>Enrolled Subjects</a>";
                html += "<a class='" + activeClass(title, currentUser, "/student/grades").trim()
                        + "' href='/student/grades'>My Grades</a>";
                html += "<a class='" + activeClass(title, currentUser, "/student/assignments").trim()
                        + "' href='/student/assignments'>Assignments</a>";
                html += "<a class='btn profile-link"
                        + activeClass(title, currentUser, "/student/profile") + "' href='/student/profile'>Profile</a>";
            } else if (currentUser.getRole().equals("Teacher")) {
                html += "<a class='" + activeClass(title, currentUser, "/teacher/dashboard").trim()
                        + "' href='/teacher/dashboard'>Dashboard</a>";
                html += "<a class='" + activeClass(title, currentUser, "/teacher/students").trim()
                        + "' href='/teacher/students'>My Classes &amp; Students</a>";
                html += "<a class='" + activeClass(title, currentUser, "/teacher/assignments").trim()
                        + "' href='/teacher/assignments'>Manage Assignments</a>";
                html += "<a class='" + activeClass(title, currentUser, "/teacher/grades").trim()
                        + "' href='/teacher/grades'>Manage Grades</a>";
                html += "<a class='btn profile-link"
                        + activeClass(title, currentUser, "/teacher/profile") + "' href='/teacher/profile'>Profile</a>";
            }
            String profileUrl = currentUser.getRole().equals("Student")
                    ? "/student/profile" : "/teacher/profile";
            html += "<span class='navbar-account'>";
            html += "<a class='navbar-avatar-link"
                    + activeClass(title, currentUser, profileUrl) + "' href='" + profileUrl
                    + "' aria-label='View profile'>";
            if (currentUser.getProfilePictureData().isEmpty()) {
                html += "<span class='navbar-avatar navbar-avatar-placeholder'>"
                        + htmlEscape(currentUser.getFullName().substring(0, 1).toUpperCase()) + "</span>";
            } else {
                html += "<img class='navbar-avatar' src='" + currentUser.getProfilePictureData()
                        + "' alt='Profile picture'>";
            }
            html += "</a>";
            html += "<button id='theme-toggle' class='theme-toggle' type='button' "
                    + "aria-label='Switch to dark mode' title='Switch to dark mode'>&#9728;</button>";
            html += "<a href='/logout'>Logout (" + htmlEscape(currentUser.getUsername()) + ")</a>";
            html += "</span>";
            html += "</div>";
        }

        if (currentUser == null) {
            html += "<div class='login-box'>";
        } else {
            html += "<div class='container'>";
        }

        if (message != null && !message.isEmpty()) {
            if (isError) {
                html += "<div class='error-box'>" + message + "</div>";
            } else {
                html += "<div class='message-box'>" + message + "</div>";
            }
        }

        html += content;
        html += "</div>";
        html += "<script>(function(){"
                + "var body=document.body;"
                + "var button=document.getElementById('theme-toggle');"
                + "var savedTheme=localStorage.getItem('school-theme');"
                + "if(savedTheme==='dark'){body.classList.add('dark-mode');}"
                + "if(!button){return;}"
                + "function updateButton(){"
                + "var dark=body.classList.contains('dark-mode');"
                + "button.innerHTML=dark?'&#9790;':'&#9728;';"
                + "button.setAttribute('aria-label',dark?'Switch to light mode':'Switch to dark mode');"
                + "button.setAttribute('title',dark?'Switch to light mode':'Switch to dark mode');"
                + "}"
                + "button.addEventListener('click',function(){"
                + "body.classList.toggle('dark-mode');"
                + "localStorage.setItem('school-theme',body.classList.contains('dark-mode')?'dark':'light');"
                + "updateButton();"
                + "});"
                + "updateButton();"
                + "})();</script>";
        html += "</body></html>";
        return html;
    }

    public static String buildLoginPage(String message, boolean isError) {
        String html = "";
        html += "<h2>School Management System</h2>";
        html += "<p>Please log in with your Student or Teacher account.</p>";
        html += "<form method='POST' action='/login'>";
        html += "<div class='form-group'><label>Username:</label>";
        html += "<input type='text' name='username' required></div>";
        html += "<div class='form-group'><label>Password:</label>";
        html += "<input type='password' name='password' required></div>";
        html += "<button type='submit'>Login</button>";
        html += "</form>";
        html += "<hr>";
        html += "<p>Don't have an account yet?</p>";
        html += "<a class='btn' href='/register'>Create Account</a>";
        return wrapPage("Login - School System", null, html, message, isError);
    }

    public static String buildRegisterPage(String message, boolean isError) {
        String html = "";
        html += "<h2>Create Account</h2>";
        html += "<p>Register a new Student or Teacher account.</p>";
        html += "<form method='POST' action='/register'>";
        html += "<div class='form-group'><label>Full Name:</label>";
        html += "<input type='text' name='fullName' required></div>";
        html += "<div class='form-group'><label>Username:</label>";
        html += "<input type='text' name='username' required></div>";
        html += "<div class='form-group'><label>Password:</label>";
        html += "<input type='password' name='password' required></div>";
        html += "<div class='form-group'><label>Account Type:</label>";
        html += "<select name='role' required>";
        html += "<option value=''>-- Select Account Type --</option>";
        html += "<option value='Student'>Student</option>";
        html += "<option value='Teacher'>Teacher</option>";
        html += "</select></div>";
        html += "<button type='submit'>Register</button> ";
        html += "<a class='btn' href='/login'>Back to Login</a>";
        html += "</form>";
        return wrapPage("Create Account - School System", null, html, message, isError);
    }

    public static String buildProfilePage(User user, String message, boolean isError) {
        String html = "";
        html += "<h2>My Profile</h2>";
        html += "<div class='profile-card'>";
        if (user.getProfilePictureData().isEmpty()) {
            html += "<div class='profile-avatar profile-avatar-placeholder' aria-label='No profile picture'>"
                    + htmlEscape(user.getFullName().substring(0, 1).toUpperCase()) + "</div>";
        } else {
            html += "<img class='profile-avatar' src='" + user.getProfilePictureData()
                    + "' alt='Profile picture'>";
        }
        html += "<div class='profile-details'>";
        html += "<h3>" + htmlEscape(user.getFullName()) + "</h3>";
        html += "<p>" + htmlEscape(user.getRole()) + " | " + htmlEscape(user.getUserId()) + "</p>";
        html += "<p><strong>Status:</strong> " + htmlEscape(user.getProfileStatus().isEmpty()
                ? "No status set" : user.getProfileStatus()) + "</p>";
        html += "</div></div>";
        html += "<h3>Update your profile</h3>";
        html += "<form method='POST' action='/profile'>";
        html += "<div class='form-group'><label for='profileStatus'>Status</label>";
        html += "<input type='text' id='profileStatus' name='profileStatus' maxlength='160' value='"
                + htmlEscape(user.getProfileStatus()) + "' placeholder='What are you up to?'></div>";
        html += "<div class='form-group'><label for='profilePicture'>Profile picture</label>";
        html += "<input type='file' id='profilePicture' accept='image/png,image/jpeg,image/gif'>";
        html += "<input type='hidden' id='profilePictureData' name='profilePictureData' value=''>";
        html += "<small>Choose a PNG, JPEG, or GIF image (up to 2 MB).</small></div>";
        html += "<button type='submit'>Save Profile</button>";
        html += "</form>";
        html += "<script>"
                + "var form=document.querySelector('form');"
                + "var picture=document.getElementById('profilePicture');"
                + "var pictureData=document.getElementById('profilePictureData');"
                + "var readingPicture=false;"
                + "form.addEventListener('submit',function(event){"
                + "if(readingPicture){event.preventDefault();return;}"
                + "if(!picture.files.length){return;}"
                + "event.preventDefault();"
                + "var file=picture.files[0];"
                + "if(file.size>2097152){alert('Choose an image smaller than 2 MB.');return;}"
                + "if(['image/png','image/jpeg','image/gif'].indexOf(file.type)===-1){"
                + "alert('Choose a PNG, JPEG, or GIF image.');return;}"
                + "readingPicture=true;"
                + "var reader=new FileReader();"
                + "reader.onload=function(){pictureData.value=reader.result;form.submit();};"
                + "reader.onerror=function(){readingPicture=false;alert('Unable to read this image.');};"
                + "reader.readAsDataURL(file);"
                + "});"
                + "</script>";
        return wrapPage("My Profile", user, html, message, isError);
    }

    private static String htmlEscape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String buildStudentDashboard(Student student, School manager) {
        String html = "";
        html += "<h2>" + student.getDashboardTitle() + "</h2>";
        html += "<div class='info-box'>";
        html += "<strong>Personal Information:</strong><br>";
        html += student.getProfileSummary();
        html += "</div>";

        ArrayList<Subject> enrolled = manager.getEnrolledSubjects(student.getUserId());
        ArrayList<Assignment> assignments = manager.getAssignmentsForStudent(student);

        html += "<h3>Quick Summary</h3>";
        html += "<p>Enrolled Subjects: <strong>" + enrolled.size() + "</strong></p>";
        html += "<p>Active Assignments: <strong>" + assignments.size() + "</strong></p>";
        html += "<a class='btn' href='/student/enroll'>Enroll in a Subject</a> ";
        html += "<a class='btn' href='/student/grades'>View Grades</a>";

        return wrapPage("Student Dashboard", student, html, null, false);
    }

    public static String buildAvailableSubjectsPage(Student student, School manager) {
        String html = "";
        html += "<h2>All Available Subjects</h2>";
        html += "<table><tr><th>Code</th><th>Subject Name</th><th>Units</th><th>Schedule</th><th>Teacher</th><th>Status</th></tr>";

        ArrayList<Subject> all = manager.getAllSubjects();
        for (int i = 0; i < all.size(); i++) {
            Subject s = all.get(i);
            Teacher t = manager.findTeacherById(s.getTeacherId());
            String teacherName = (t != null) ? t.getFullName() : "Assigned Faculty";
            boolean enrolled = manager.isStudentEnrolled(student.getUserId(), s.getSubjectCode());

            html += "<tr>";
            html += "<td>" + s.getSubjectCode() + "</td>";
            html += "<td>" + s.getSubjectName() + "</td>";
            html += "<td>" + s.getUnits() + "</td>";
            html += "<td>" + s.getSchedule() + "</td>";
            html += "<td>" + teacherName + "</td>";
            html += "<td>" + (enrolled ? "Enrolled" : "Available") + "</td>";
            html += "</tr>";
        }
        html += "</table>";
        html += "<a class='btn' href='/student/enroll'>Go to Subject Enrollment</a>";
        return wrapPage("Available Subjects", student, html, null, false);
    }

    public static String buildEnrollmentPage(Student student, School manager, String message, boolean isError) {
        String html = "";
        html += "<h2>Subject Enrollment</h2>";

        ArrayList<Subject> available = manager.getAvailableSubjectsForStudent(student.getUserId());
        if (available.isEmpty()) {
            html += "<p>You are already enrolled in all available subjects.</p>";
        } else {
            html += "<form method='POST' action='/student/enroll'>";
            html += "<div class='form-group'><label>Select a Subject to Enroll:</label>";
            html += "<select name='subjectCode' required>";
            for (int i = 0; i < available.size(); i++) {
                Subject s = available.get(i);
                html += "<option value='" + s.getSubjectCode() + "'>";
                html += s.getSubjectCode() + " - " + s.getSubjectName();
                html += " (" + s.getSchedule() + ")</option>";
            }
            html += "</select></div>";
            html += "<button type='submit'>Confirm Enrollment</button>";
            html += "</form>";
        }

        html += "<br><a href='/student/enrolled'>View My Enrolled Subjects</a>";
        return wrapPage("Enroll Subject", student, html, message, isError);
    }

    public static String buildEnrolledSubjectsPage(Student student, School manager) {
        String html = "";
        html += "<h2>My Enrolled Subjects</h2>";
        ArrayList<Subject> enrolled = manager.getEnrolledSubjects(student.getUserId());

        if (enrolled.isEmpty()) {
            html += "<p>You have no enrolled subjects yet.</p>";
        } else {
            html += "<table><tr><th>Code</th><th>Subject Name</th><th>Units</th><th>Schedule</th><th>Instructor</th></tr>";
            for (int i = 0; i < enrolled.size(); i++) {
                Subject s = enrolled.get(i);
                Teacher t = manager.findTeacherById(s.getTeacherId());
                String teacherName = (t != null) ? t.getFullName() : "Assigned Faculty";
                html += "<tr>";
                html += "<td>" + s.getSubjectCode() + "</td>";
                html += "<td>" + s.getSubjectName() + "</td>";
                html += "<td>" + s.getUnits() + "</td>";
                html += "<td>" + s.getSchedule() + "</td>";
                html += "<td>" + teacherName + "</td>";
                html += "</tr>";
            }
            html += "</table>";
        }
        return wrapPage("Enrolled Subjects", student, html, null, false);
    }

    public static String buildStudentGradesPage(Student student, School manager) {
        String html = "";
        html += "<h2>My Grades</h2>";
        ArrayList<Subject> enrolled = manager.getEnrolledSubjects(student.getUserId());

        if (enrolled.isEmpty()) {
            html += "<p>You are not enrolled in any subjects.</p>";
        } else {
            html += "<table><tr><th>Subject Code</th><th>Subject Name</th><th>Grade</th><th>Remarks</th></tr>";
            for (int i = 0; i < enrolled.size(); i++) {
                Subject s = enrolled.get(i);
                Grade g = manager.getGrade(student.getUserId(), s.getSubjectCode());
                html += "<tr>";
                html += "<td>" + s.getSubjectCode() + "</td>";
                html += "<td>" + s.getSubjectName() + "</td>";
                if (g != null) {
                    html += "<td>" + g.getScore() + "</td>";
                    html += "<td>" + g.getRemarks() + "</td>";
                } else {
                    html += "<td>Not yet graded</td>";
                    html += "<td>Pending</td>";
                }
                html += "</tr>";
            }
            html += "</table>";
        }
        return wrapPage("My Grades", student, html, null, false);
    }

    public static String buildStudentAssignmentsPage(Student student, School manager) {
        String html = "";
        html += "<h2>My Assignments</h2>";
        ArrayList<Assignment> list = manager.getAssignmentsForStudent(student);

        if (list.isEmpty()) {
            html += "<p>No assignments posted for your enrolled subjects.</p>";
        } else {
            html += "<table><tr><th>Subject</th><th>Title</th><th>Description</th><th>Due Date</th></tr>";
            for (int i = 0; i < list.size(); i++) {
                Assignment a = list.get(i);
                html += "<tr>";
                html += "<td>" + a.getSubjectCode() + "</td>";
                html += "<td>" + a.getTitle() + "</td>";
                html += "<td>" + a.getDescription() + "</td>";
                html += "<td>" + a.getDueDate() + "</td>";
                html += "</tr>";
            }
            html += "</table>";
        }
        return wrapPage("My Assignments", student, html, null, false);
    }

    public static String buildTeacherDashboard(Teacher teacher, School manager) {
        String html = "";
        html += "<h2>" + teacher.getDashboardTitle() + "</h2>";
        html += "<div class='info-box'>";
        html += "<strong>Faculty Information:</strong><br>";
        html += teacher.getProfileSummary();
        html += "</div>";

        ArrayList<Subject> mySubjects = manager.getSubjectsByTeacher(teacher.getUserId());
        html += "<h3>My Assigned Subjects</h3>";
        html += "<table><tr><th>Code</th><th>Subject Name</th><th>Units</th><th>Schedule</th><th>Enrolled Students</th></tr>";
        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            int count = manager.getStudentsInSubject(s.getSubjectCode()).size();
            html += "<tr>";
            html += "<td>" + s.getSubjectCode() + "</td>";
            html += "<td>" + s.getSubjectName() + "</td>";
            html += "<td>" + s.getUnits() + "</td>";
            html += "<td>" + s.getSchedule() + "</td>";
            html += "<td>" + count + "</td>";
            html += "</tr>";
        }
        html += "</table>";

        html += "<a class='btn' href='/teacher/students'>Manage Classes & Students</a> ";
        html += "<a class='btn' href='/teacher/assignments'>Create Assignment</a> ";
        html += "<a class='btn' href='/teacher/grades'>Enter Grades</a>";
        return wrapPage("Teacher Dashboard", teacher, html, null, false);
    }

    public static String buildTeacherStudentsPage(Teacher teacher, School manager, String message, boolean isError) {
        String html = "";
        html += "<h2>Manage Assigned Subjects & Enrolled Students</h2>";

        ArrayList<Subject> mySubjects = manager.getSubjectsByTeacher(teacher.getUserId());

        html += "<h3>Update Subject Schedule</h3>";
        html += "<form method='POST' action='/teacher/update-subject'>";
        html += "<div class='form-group'><label>Select Assigned Subject:</label>";
        html += "<select name='subjectCode' required>";
        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            html += "<option value='" + s.getSubjectCode() + "'>";
            html += s.getSubjectCode() + " - " + s.getSubjectName() + "</option>";
        }
        html += "</select></div>";
        html += "<div class='form-group'><label>New Schedule:</label>";
        html += "<input type='text' name='schedule' placeholder='e.g. MWF 10:00 AM - 11:00 AM' required></div>";
        html += "<button type='submit'>Update Schedule</button></form><hr>";

        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            html += "<h3>" + s.getSubjectCode() + " - " + s.getSubjectName() + "</h3>";
            ArrayList<Student> students = manager.getStudentsInSubject(s.getSubjectCode());
            if (students.isEmpty()) {
                html += "<p>No students enrolled in this subject yet.</p>";
            } else {
                html += "<table><tr><th>Student ID</th><th>Full Name</th><th>Course</th><th>Year Level</th></tr>";
                for (int j = 0; j < students.size(); j++) {
                    Student st = students.get(j);
                    html += "<tr>";
                    html += "<td>" + st.getUserId() + "</td>";
                    html += "<td>" + st.getFullName() + "</td>";
                    html += "<td>" + st.getCourse() + "</td>";
                    html += "<td>" + st.getYearLevel() + "</td>";
                    html += "</tr>";
                }
                html += "</table>";
            }
        }
        return wrapPage("Student Management", teacher, html, message, isError);
    }

    public static String buildTeacherAssignmentsPage(Teacher teacher, School manager, String message, boolean isError) {
        String html = "";
        html += "<h2>Assignment Management</h2>";

        ArrayList<Subject> mySubjects = manager.getSubjectsByTeacher(teacher.getUserId());
        html += "<form method='POST' action='/teacher/assignments'>";
        html += "<div class='form-group'><label>Subject:</label>";
        html += "<select name='subjectCode' required>";
        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            html += "<option value='" + s.getSubjectCode() + "'>";
            html += s.getSubjectCode() + " - " + s.getSubjectName() + "</option>";
        }
        html += "</select></div>";

        html += "<div class='form-group'><label>Assignment Title:</label>";
        html += "<input type='text' name='title' required></div>";

        html += "<div class='form-group'><label>Description / Instructions:</label>";
        html += "<textarea name='description' rows='3' required></textarea></div>";

        html += "<div class='form-group'><label>Due Date:</label>";
        html += "<input type='text' name='dueDate' placeholder='YYYY-MM-DD' required></div>";

        html += "<button type='submit'>Create Assignment</button>";
        html += "</form><hr>";

        html += "<h3>Assignments I Created</h3>";
        ArrayList<Assignment> myAssignments = manager.getAssignmentsByTeacher(teacher.getUserId());
        if (myAssignments.isEmpty()) {
            html += "<p>You have not created any assignments yet.</p>";
        } else {
            html += "<table><tr><th>ID</th><th>Subject</th><th>Title</th><th>Description</th><th>Due Date</th></tr>";
            for (int i = 0; i < myAssignments.size(); i++) {
                Assignment a = myAssignments.get(i);
                html += "<tr>";
                html += "<td>" + a.getAssignmentId() + "</td>";
                html += "<td>" + a.getSubjectCode() + "</td>";
                html += "<td>" + a.getTitle() + "</td>";
                html += "<td>" + a.getDescription() + "</td>";
                html += "<td>" + a.getDueDate() + "</td>";
                html += "</tr>";
            }
            html += "</table>";
        }
        return wrapPage("Manage Assignments", teacher, html, message, isError);
    }

    public static String buildTeacherGradesPage(Teacher teacher, School manager, String message, boolean isError) {
        String html = "";
        html += "<h2>Grade Management</h2>";

        ArrayList<Subject> mySubjects = manager.getSubjectsByTeacher(teacher.getUserId());

        html += "<form method='POST' action='/teacher/grades'>";
        html += "<div class='form-group'><label>Select Subject & Enrolled Student:</label>";
        html += "<select name='studentSubject' required>";
        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            ArrayList<Student> students = manager.getStudentsInSubject(s.getSubjectCode());
            for (int j = 0; j < students.size(); j++) {
                Student st = students.get(j);
                html += "<option value='" + st.getUserId() + "|" + s.getSubjectCode() + "'>";
                html += s.getSubjectCode() + " - " + st.getFullName() + " (" + st.getUserId() + ")";
                html += "</option>";
            }
        }
        html += "</select></div>";

        html += "<div class='form-group'><label>Grade (0 - 100):</label>";
        html += "<input type='number' step='0.1' min='0' max='100' name='score' required></div>";

        html += "<button type='submit'>Save / Update Grade</button>";
        html += "</form><hr>";

        html += "<h3>Current Student Grades in My Classes</h3>";
        html += "<table><tr><th>Subject</th><th>Student ID</th><th>Student Name</th><th>Grade</th><th>Remarks</th></tr>";
        for (int i = 0; i < mySubjects.size(); i++) {
            Subject s = mySubjects.get(i);
            ArrayList<Student> students = manager.getStudentsInSubject(s.getSubjectCode());
            for (int j = 0; j < students.size(); j++) {
                Student st = students.get(j);
                Grade g = manager.getGrade(st.getUserId(), s.getSubjectCode());
                html += "<tr>";
                html += "<td>" + s.getSubjectCode() + "</td>";
                html += "<td>" + st.getUserId() + "</td>";
                html += "<td>" + st.getFullName() + "</td>";
                if (g != null) {
                    html += "<td>" + g.getScore() + "</td>";
                    html += "<td>" + g.getRemarks() + "</td>";
                } else {
                    html += "<td>No grade yet</td>";
                    html += "<td>-</td>";
                }
                html += "</tr>";
            }
        }
        html += "</table>";
        return wrapPage("Manage Grades", teacher, html, message, isError);
    }
}