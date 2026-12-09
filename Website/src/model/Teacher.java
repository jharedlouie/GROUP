package model;

public class Teacher extends User {
    private String department;

    public Teacher(String userId, String username, String password, String fullName, String department) {
        super(userId, username, password, fullName);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // Method Overriding (Dynamic Polymorphism)
    @Override
    public String getRole() {
        return "Teacher";
    }

    @Override
    public String getDashboardTitle() {
        return "Faculty Portal - Welcome, Prof. " + getFullName();
    }

    @Override
    public String getProfileSummary() {
        return super.getProfileSummary() + " | Department: " + department;
    }
}