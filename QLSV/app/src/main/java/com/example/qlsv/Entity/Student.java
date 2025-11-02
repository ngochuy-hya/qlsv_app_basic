package com.example.qlsv.Entity;

public class Student {
    private Integer id;
    private String studentCode;
    private String fullName;
    private String dob;
    private String address;
    private String image;
    private String email;
    private ClassEntity classEntity;

    public Student() {}

    public Student(Integer id, String studentCode, String fullName, String dob, String address, String image,String email,ClassEntity classEntity) {
        this.id = id;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.dob = dob;
        this.address = address;
        this.setImage(image);
        this.email = email;
        this.classEntity = classEntity;
    }

    public Student(String studentCode, String fullName, String dob, String address,String email, ClassEntity classEntity) {
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.dob = dob;
        this.address = address;
        this.email = email;
        this.classEntity = classEntity;
    }

    // Getter – Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public ClassEntity getClassEntity() { return classEntity; }
    public void setClassEntity(ClassEntity classEntity) { this.classEntity = classEntity; }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}