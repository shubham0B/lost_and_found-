package model;

import java.sql.Timestamp;

/**
 * Model class representing a User (Student or Administrator).
 */
public class User {

    private int userId;
    private String name;
    private String studentId;
    private String email;
    private String passwordHash;
    private String phone;
    private String department;
    private String semester;
    private String role; // "STUDENT" or "ADMIN"
    private Timestamp createdAt;

    public User() {
    }

    public User(int userId, String name, String studentId, String email, String passwordHash,
                String phone, String department, String semester, String role, Timestamp createdAt) {
        this.userId = userId;
        this.name = name;
        this.studentId = studentId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
        this.role = role;
        this.createdAt = createdAt;
    }

    public User(String name, String studentId, String email, String passwordHash,
                String phone, String department, String semester, String role) {
        this.name = name;
        this.studentId = studentId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
        this.role = role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(role);
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
