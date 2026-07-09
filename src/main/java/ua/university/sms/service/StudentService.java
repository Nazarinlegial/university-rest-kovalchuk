package ua.university.sms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.DtoMapper;
import ua.university.sms.model.dto.StudentDtos.StudentRequest;
import ua.university.sms.model.dto.StudentDtos.StudentResponse;
import ua.university.sms.model.entity.Student;
import ua.university.sms.repository.StudentRepository;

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
