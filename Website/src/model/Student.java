package model;

public class Student extends User {
    private String course;
    private int yearLevel;

    public Student(String userId, String username, String password, String fullName, String course, int yearLevel) {
        super(userId, username, password, fullName);
        this.course = course;
        this.yearLevel = yearLevel;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(int yearLevel) {
        this.yearLevel = yearLevel;
    }

    // Method Overriding (Dynamic Polymorphism)
    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getDashboardTitle() {
        return "Student Portal - Welcome, " + getFullName();
    }

    @Override
    public String getProfileSummary() {
        return super.getProfileSummary() + " | Course: " + course + " | Year Level: " + yearLevel;
    }
}