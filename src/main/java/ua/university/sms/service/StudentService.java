package ua.university.sms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.DtoMapper;
import ua.university.sms.model.dto.StudentDtos.StudentRequest;
import ua.university.sms.model.dto.StudentDtos.StudentResponse;
import ua.university.sms.model.entity.Student;
import ua.university.sms.model.enums.StudentStatus;
import ua.university.sms.repository.StudentRepository;
import ua.university.sms.util.GpaCalculator;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return DtoMapper.toStudentResponse(repository.findAll());
    }

    /** Фільтрація за статусом і/або роком навчання (обидва параметри опціональні). */
    @Transactional(readOnly = true)
    public List<StudentResponse> findByFilters(StudentStatus status, Integer year) {
        List<Student> students;
        if (status != null && year != null) {
            students = repository.findByStatusAndEnrollmentYear(status, year);
        } else if (status != null) {
            students = repository.findByStatus(status);
        } else if (year != null) {
            students = repository.findByEnrollmentYear(year);
        } else {
            students = repository.findAll();
        }
        return DtoMapper.toStudentResponse(students);
    }

    /** Пошук студента за частиною імені / прізвища / email. */
    @Transactional(readOnly = true)
    public List<StudentResponse> search(String query) {
        return DtoMapper.toStudentResponse(repository.search(query));
    }

    /** Студенти, які мають хоча б один неоплачений курс. */
    @Transactional(readOnly = true)
    public List<StudentResponse> findUnpaid() {
        return DtoMapper.toStudentResponse(repository.findStudentsWithUnpaidCourses());
    }

    /** Топ-N студентів за найвищим GPA. */
    @Transactional(readOnly = true)
    public List<StudentResponse> findTopByGpa(int limit) {
        return repository.findAll().stream()
                .sorted((a, b) -> Double.compare(
                        GpaCalculator.weighted(b.getEnrollments()),
                        GpaCalculator.weighted(a.getEnrollments())))
                .limit(limit)
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        return DtoMapper.toResponse(requireStudent(id));
    }

    public StudentResponse create(StudentRequest request) {
        Student student = new Student();
        applyRequest(student, request);
        return DtoMapper.toResponse(repository.save(student));
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = requireStudent(id);
        applyRequest(student, request);
        return DtoMapper.toResponse(repository.save(student));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Student", id);
        }
        repository.deleteById(id);
    }

    /** Повертає entity Student (для внутрішнього використання сервісами). */
    @Transactional(readOnly = true)
    public Student getEntityById(Long id) {
        return requireStudent(id);
    }

    private Student requireStudent(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student", id));
    }

    private void applyRequest(Student student, StudentRequest r) {
        student.setFirstName(r.firstName());
        student.setLastName(r.lastName());
        student.setEmail(r.email());
        student.setEnrollmentYear(r.enrollmentYear());
        student.setStatus(r.status());
    }
}
