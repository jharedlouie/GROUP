package manager;

import interfaces.EnrollmentManager;
import interfaces.GradeManager;
import java.util.ArrayList;
import model.Assignment;
import model.Enrollment;
import model.Grade;
import model.Student;
import model.Subject;
import model.Teacher;
import model.User;

public class School implements EnrollmentManager, GradeManager {
    private ArrayList<User> users;
    private ArrayList<Subject> subjects;
    private ArrayList<Enrollment> enrollments;
    private ArrayList<Assignment> assignments;
    private ArrayList<Grade> grades;

    public School() {
        users = new ArrayList<User>();
        subjects = new ArrayList<Subject>();
        enrollments = new ArrayList<Enrollment>();
        assignments = new ArrayList<Assignment>();
        grades = new ArrayList<Grade>();

        loadSampleData();
    }

    private void loadSampleData() {
        users.add(new Student("S100", "admin_student", "pass1234", "Default Student", "BS Information Technology", 1));

        subjects.add(new Subject("IT1908", "Object-Oriented Programming", 3, "MWF 9:00 AM - 10:00 AM", "T100"));
        subjects.add(new Subject("IT1909", "Web Systems and Technologies", 3, "TTH 1:00 PM - 2:30 PM", "T100"));
        subjects.add(new Subject("GE101", "Purposive Communication", 3, "MWF 11:00 AM - 12:00 PM", "T100"));
        subjects.add(new Subject("CS102", "Data Structures and Algorithms", 3, "TTH 3:00 PM - 4:30 PM", "T100"));
    }

    public boolean isUsernameTaken(String username) {
        if (username == null) {
            return true;
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }

    public String registerUser(String fullName, String username, String password, String role) {
        if (fullName == null || fullName.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || role == null || role.trim().isEmpty()) {
            return "All fields are required.";
        }

        String cleanName = fullName.trim();
        String cleanUsername = username.trim();
        String cleanPassword = password.trim();

        if (isUsernameTaken(cleanUsername)) {
            return "Username already exists. Please choose another one.";
        }

        if (role.equals("Student")) {
            String studentId = "S" + (100 + users.size() + 1);
            User newStudent = new Student(studentId, cleanUsername, cleanPassword, cleanName, "BS Information Technology", 1);
            users.add(newStudent);
            return "SUCCESS";
        } else if (role.equals("Teacher")) {
            String teacherId = "T" + (100 + users.size() + 1);
            User newTeacher = new Teacher(teacherId, cleanUsername, cleanPassword, cleanName, "General Faculty");
            users.add(newTeacher);
            return "SUCCESS";
        } else {
            return "Please select a valid account type (Student or Teacher).";
        }
    }

    public User login(String username, String password) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public User findUserById(String userId) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(userId)) {
                return users.get(i);
            }
        }
        return null;
    }

    public Student findStudentById(String studentId) {
        User u = findUserById(studentId);
        if (u instanceof Student) {
            return (Student) u;
        }
        return null;
    }

    public Teacher findTeacherById(String teacherId) {
        User u = findUserById(teacherId);
        if (u instanceof Teacher) {
            return (Teacher) u;
        }
        return null;
    }

    public ArrayList<Subject> getAllSubjects() {
        return subjects;
    }

    public Subject findSubjectByCode(String subjectCode) {
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getSubjectCode().equals(subjectCode)) {
                return subjects.get(i);
            }
        }
        return null;
    }

    public ArrayList<Subject> getSubjectsByTeacher(String teacherId) {
        ArrayList<Subject> teacherSubjects = new ArrayList<Subject>();
        for (int i = 0; i < subjects.size(); i++) {
            Subject s = subjects.get(i);
            if (s.getTeacherId().equals(teacherId) || s.getTeacherId().equals("T100")) {
                teacherSubjects.add(s);
            }
        }
        return teacherSubjects;
    }

    public boolean updateSubjectSchedule(String teacherId, String subjectCode, String newSchedule) {
        Subject sub = findSubjectByCode(subjectCode);
        ArrayList<Subject> allowedSubjects = getSubjectsByTeacher(teacherId);
        boolean canManage = false;
        for (int i = 0; i < allowedSubjects.size(); i++) {
            if (allowedSubjects.get(i).getSubjectCode().equals(subjectCode)) {
                canManage = true;
                break;
            }
        }
        if (sub != null && canManage) {
            sub.setSchedule(newSchedule);
            return true;
        }
        return false;
    }

    public ArrayList<Student> getStudentsInSubject(String subjectCode) {
        ArrayList<Student> enrolledStudents = new ArrayList<Student>();
        for (int i = 0; i < enrollments.size(); i++) {
            Enrollment e = enrollments.get(i);
            if (e.getSubjectCode().equals(subjectCode) && e.isEnrolled()) {
                Student s = findStudentById(e.getStudentId());
                if (s != null) {
                    enrolledStudents.add(s);
                }
            }
        }
        return enrolledStudents;
    }

    @Override
    public boolean isStudentEnrolled(String studentId, String subjectCode) {
        for (int i = 0; i < enrollments.size(); i++) {
            Enrollment e = enrollments.get(i);
            if (e.getStudentId().equals(studentId) && e.getSubjectCode().equals(subjectCode) && e.isEnrolled()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean enrollStudent(String studentId, String subjectCode) {
        if (findStudentById(studentId) == null || findSubjectByCode(subjectCode) == null) {
            return false;
        }
        if (isStudentEnrolled(studentId, subjectCode)) {
            return false;
        }
        enrollments.add(new Enrollment(studentId, subjectCode, true));
        return true;
    }

    @Override
    public ArrayList<Subject> getEnrolledSubjects(String studentId) {
        ArrayList<Subject> list = new ArrayList<Subject>();
        for (int i = 0; i < enrollments.size(); i++) {
            Enrollment e = enrollments.get(i);
            if (e.getStudentId().equals(studentId) && e.isEnrolled()) {
                Subject s = findSubjectByCode(e.getSubjectCode());
                if (s != null) {
                    list.add(s);
                }
            }
        }
        return list;
    }

    @Override
    public ArrayList<Subject> getAvailableSubjectsForStudent(String studentId) {
        ArrayList<Subject> available = new ArrayList<Subject>();
        for (int i = 0; i < subjects.size(); i++) {
            Subject s = subjects.get(i);
            if (!isStudentEnrolled(studentId, s.getSubjectCode())) {
                available.add(s);
            }
        }
        return available;
    }

    public void addAssignment(String subjectCode, String teacherId, String title, String description, String dueDate) {
        String id = "A" + (assignments.size() + 1);
        assignments.add(new Assignment(id, subjectCode, teacherId, title, description, dueDate));
    }

    public ArrayList<Assignment> getAssignmentsByTeacher(String teacherId) {
        ArrayList<Assignment> list = new ArrayList<Assignment>();
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getTeacherId().equals(teacherId)) {
                list.add(assignments.get(i));
            }
        }
        return list;
    }

    public ArrayList<Assignment> getAssignmentsForStudent(Student student) {
        ArrayList<Assignment> list = new ArrayList<Assignment>();
        for (int i = 0; i < assignments.size(); i++) {
            Assignment a = assignments.get(i);
            if (isStudentEnrolled(student.getUserId(), a.getSubjectCode())) {
                list.add(a);
            }
        }
        return list;
    }

    @Override
    public void saveOrUpdateGrade(String studentId, String subjectCode, double score) {
        String remarks;
        if (score >= 75.0) {
            remarks = "Passed";
        } else {
            remarks = "Failed";
        }

        for (int i = 0; i < grades.size(); i++) {
            Grade g = grades.get(i);
            if (g.getStudentId().equals(studentId) && g.getSubjectCode().equals(subjectCode)) {
                g.setScore(score);
                g.setRemarks(remarks);
                return;
            }
        }

        grades.add(new Grade(studentId, subjectCode, score, remarks));
    }

    @Override
    public Grade getGrade(String studentId, String subjectCode) {
        for (int i = 0; i < grades.size(); i++) {
            Grade g = grades.get(i);
            if (g.getStudentId().equals(studentId) && g.getSubjectCode().equals(subjectCode)) {
                return g;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Grade> getGradesByStudent(String studentId) {
        ArrayList<Grade> list = new ArrayList<Grade>();
        for (int i = 0; i < grades.size(); i++) {
            if (grades.get(i).getStudentId().equals(studentId)) {
                list.add(grades.get(i));
            }
        }
        return list;
    }
}