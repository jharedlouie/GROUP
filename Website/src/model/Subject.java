package model;

public class Subject {
    private String subjectCode;
    private String subjectName;
    private int units;
    private String schedule;
    private String teacherId;

    public Subject(String subjectCode, String subjectName, int units, String schedule, String teacherId) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.units = units;
        this.schedule = schedule;
        this.teacherId = teacherId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }
}