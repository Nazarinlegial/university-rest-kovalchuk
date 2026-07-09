package ua.university.sms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.DtoMapper;
import ua.university.sms.model.dto.EnrollmentDtos.EnrollmentRequest;
import ua.university.sms.model.dto.EnrollmentDtos.EnrollmentResponse;
import ua.university.sms.model.dto.EnrollmentDtos.GpaResponse;
import ua.university.sms.model.dto.EnrollmentDtos.TranscriptItem;
import ua.university.sms.model.dto.EnrollmentDtos.TranscriptResponse;
import ua.university.sms.model.entity.Course;
import ua.university.sms.model.entity.Enrollment;
import ua.university.sms.model.entity.Student;
import ua.university.sms.model.enums.Grade;
import ua.university.sms.repository.EnrollmentRepository;

import java.util.List;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository repository,
                             StudentService studentService,
                             CourseService courseService) {
        this.repository = repository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    public EnrollmentResponse create(EnrollmentRequest request) {
        Student student = studentService.getEntityById(request.studentId());
        Course course = courseService.getEntityById(request.courseId());

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setSemester(request.semester());
        enrollment.setYear(request.year());
        enrollment.setPaid(Boolean.TRUE.equals(request.paid()));
        return DtoMapper.toResponse(repository.save(enrollment));
    }

    public EnrollmentResponse setGrade(Long id, Grade grade) {
        Enrollment enrollment = requireEnrollment(id);
        enrollment.setGrade(grade);
        return DtoMapper.toResponse(repository.save(enrollment));
    }

    public EnrollmentResponse setPaid(Long id, Boolean paid) {
        Enrollment enrollment = requireEnrollment(id);
        enrollment.setPaid(paid);
        return DtoMapper.toResponse(repository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public TranscriptResponse getTranscript(Long studentId) {
        Student student = studentService.getEntityById(studentId);
        List<Enrollment> enrollments = repository.findByStudentId(studentId);

        List<TranscriptItem> items = enrollments.stream()
                .map(e -> new TranscriptItem(
                        e.getCourse().getName(),
                        e.getCourse().getCredits(),
                        e.getSemester(),
                        e.getYear(),
                        e.getGrade()
                ))
                .toList();

        return new TranscriptResponse(
                student.getId(),
                DtoMapper.fullName(student),
                student.getEmail(),
                items,
                calculateGpa(enrollments)
        );
    }

    @Transactional(readOnly = true)
    public GpaResponse getGpa(Long studentId) {
        List<Enrollment> enrollments = repository.findByStudentId(studentId);
        return new GpaResponse(calculateGpa(enrollments));
    }

    /** Зважене по кредитах GPA лише для зарахувань з виставленою оцінкою. */
    private double calculateGpa(List<Enrollment> enrollments) {
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            if (e.getGrade() != null) {
                int credits = e.getCourse().getCredits();
                totalPoints += e.getGrade().getGradePoint() * credits;
                totalCredits += credits;
            }
        }
        if (totalCredits == 0) {
            return 0.0;
        }
        return Math.round((totalPoints / totalCredits) * 100.0) / 100.0;
    }

    private Enrollment requireEnrollment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment", id));
    }
}
