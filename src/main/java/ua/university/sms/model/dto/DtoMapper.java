package ua.university.sms.model.dto;

import ua.university.sms.model.entity.Course;
import ua.university.sms.model.entity.Enrollment;
import ua.university.sms.model.entity.Student;
import ua.university.sms.model.entity.Teacher;

import java.util.List;

/** Перетворення JPA-сутностей у DTO-відповіді (уникнення передачі сутностей назовні). */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static StudentDtos.StudentResponse toResponse(Student s) {
        return new StudentDtos.StudentResponse(
                s.getId(), s.getFirstName(), s.getLastName(),
                s.getEmail(), s.getEnrollmentYear(), s.getStatus()
        );
    }

    public static List<StudentDtos.StudentResponse> toStudentResponse(List<Student> students) {
        return students.stream().map(DtoMapper::toResponse).toList();
    }

    public static TeacherDtos.TeacherResponse toResponse(Teacher t) {
        return new TeacherDtos.TeacherResponse(
                t.getId(), t.getFirstName(), t.getLastName(),
                t.getEmail(), t.getDateOfBirth(), t.getPosition()
        );
    }

    public static List<TeacherDtos.TeacherResponse> toTeacherResponse(List<Teacher> teachers) {
        return teachers.stream().map(DtoMapper::toResponse).toList();
    }

    public static CourseDtos.CourseResponse toResponse(Course c) {
        Teacher teacher = c.getTeacher();
        String teacherName = teacher == null ? null
                : teacher.getFirstName() + " " + teacher.getLastName();
        return new CourseDtos.CourseResponse(
                c.getId(), c.getName(), c.getCredits(), c.getDescription(),
                teacher == null ? null : teacher.getId(),
                teacherName
        );
    }

    public static List<CourseDtos.CourseResponse> toCourseResponse(List<Course> courses) {
        return courses.stream().map(DtoMapper::toResponse).toList();
    }

    public static EnrollmentDtos.EnrollmentResponse toResponse(Enrollment e) {
        Student student = e.getStudent();
        Course course = e.getCourse();
        String studentName = student == null ? null
                : student.getFirstName() + " " + student.getLastName();
        return new EnrollmentDtos.EnrollmentResponse(
                e.getId(),
                student == null ? null : student.getId(),
                studentName,
                course == null ? null : course.getId(),
                course == null ? null : course.getName(),
                course == null ? null : course.getCredits(),
                e.getSemester(), e.getYear(), e.getPaid(), e.getGrade()
        );
    }

    public static String fullName(Student s) {
        return s.getFirstName() + " " + s.getLastName();
    }
}
