package ua.university.sms.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import ua.university.sms.model.enums.Grade;

import java.util.Objects;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "course_id", "semester", "enrollment_year"})
})
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer semester;

    @Column(name = "enrollment_year", nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Boolean paid = false;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public Enrollment() {
    }

    public Long getId() { return id; }
    public Integer getSemester() { return semester; }
    public Integer getYear() { return year; }
    public Boolean getPaid() { return paid; }
    public Grade getGrade() { return grade; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }

    public void setId(Long id) { this.id = id; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setYear(Integer year) { this.year = year; }
    public void setPaid(Boolean paid) { this.paid = paid; }
    public void setGrade(Grade grade) { this.grade = grade; }
    public void setStudent(Student student) { this.student = student; }
    public void setCourse(Course course) { this.course = course; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment e)) return false;
        return id != null && id.equals(e.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Enrollment{id=" + id + ", student=" + (student == null ? null : student.getId())
                + ", course=" + (course == null ? null : course.getId())
                + ", semester=" + semester + ", year=" + year
                + ", paid=" + paid + ", grade=" + grade + "}";
    }
}
