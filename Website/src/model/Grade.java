package model;

public class Grade {
    private String studentId;
    private String subjectCode;
    private double score;
    private String remarks;

    public Grade(String studentId, String subjectCode, double score, String remarks) {
        this.studentId = studentId;
        this.subjectCode = subjectCode;
        this.score = score;
        this.remarks = remarks;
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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}