package interfaces;

import java.util.ArrayList;
import model.Grade;

public interface GradeManager {
    void saveOrUpdateGrade(String studentId, String subjectCode, double score);
    Grade getGrade(String studentId, String subjectCode);
    ArrayList<Grade> getGradesByStudent(String studentId);
}