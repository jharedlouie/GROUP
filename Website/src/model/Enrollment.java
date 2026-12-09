package model;

public class Enrollment {
    private String studentId;
    private String subjectCode;
    private boolean enrolled;

    public Enrollment(String studentId, String subjectCode, boolean enrolled) {
        this.studentId = studentId;
        this.subjectCode = subjectCode;
        this.enrolled = enrolled;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public boolean isEnrolled() {
        return enrolled;
    }

    public void setEnrolled(boolean enrolled) {
        this.enrolled = enrolled;
    }
}