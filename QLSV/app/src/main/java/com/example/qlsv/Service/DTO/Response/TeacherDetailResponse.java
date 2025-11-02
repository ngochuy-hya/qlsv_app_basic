package com.example.qlsv.Service.DTO.Response;

import java.util.List;

public class TeacherDetailResponse {
    private int id;
    private String fullName;
    private String specialization;
    private String phone;
    private String email;
    private String image;
    private List<ClassInfo> classes;

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public List<ClassInfo> getClasses() {
        return classes;
    }

    public void setClasses(List<ClassInfo> classes) {
        this.classes = classes;
    }

    // Inner Class: ClassInfo
    public static class ClassInfo {
        private int id;
        private String name;
        private TrainingProgramInfo trainingProgram;
        private List<ScheduleInfo> schedules;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public TrainingProgramInfo getTrainingProgram() {
            return trainingProgram;
        }

        public void setTrainingProgram(TrainingProgramInfo trainingProgram) {
            this.trainingProgram = trainingProgram;
        }

        public List<ScheduleInfo> getSchedules() {
            return schedules;
        }

        public void setSchedules(List<ScheduleInfo> schedules) {
            this.schedules = schedules;
        }
    }

    // Inner Class: TrainingProgramInfo
    public static class TrainingProgramInfo {
        private int id;
        private String name;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    // Inner Class: ScheduleInfo
    public static class ScheduleInfo {
        private int id;
        private String startDate;
        private String lessonPlan;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getLessonPlan() {
            return lessonPlan;
        }

        public void setLessonPlan(String lessonPlan) {
            this.lessonPlan = lessonPlan;
        }
    }
}
