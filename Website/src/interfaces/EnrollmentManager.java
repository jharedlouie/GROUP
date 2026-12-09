package interfaces;

import java.util.ArrayList;
import model.Subject;

public interface EnrollmentManager {
    boolean enrollStudent(String studentId, String subjectCode);
    boolean isStudentEnrolled(String studentId, String subjectCode);
    ArrayList<Subject> getEnrolledSubjects(String studentId);
    ArrayList<Subject> getAvailableSubjectsForStudent(String studentId);
}