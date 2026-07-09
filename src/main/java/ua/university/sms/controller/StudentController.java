package ua.university.sms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ua.university.sms.model.dto.EnrollmentDtos.TranscriptResponse;
import ua.university.sms.model.dto.StudentDtos.StudentRequest;
import ua.university.sms.model.dto.StudentDtos.StudentResponse;
import ua.university.sms.model.enums.StudentStatus;
import ua.university.sms.service.EnrollmentService;
import ua.university.sms.service.StudentService;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "CRUD, фільтрація, пошук, транскрипти")
public class StudentController {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    public StudentController(StudentService studentService, EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    @Operation(summary = "Список студентів з опціональною фільтрацією (?status=&year=)")
    @GetMapping
    public List<StudentResponse> getAll(
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(required = false) Integer year) {
        return studentService.findByFilters(status, year);
    }

    @Operation(summary = "Отримати студента за id")
    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @Operation(summary = "Створити студента")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @Operation(summary = "Оновити студента")
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @Operation(summary = "Видалити студента")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }

    @Operation(summary = "Пошук студента за частиною імені / прізвища / email")
    @GetMapping("/search")
    public List<StudentResponse> search(@RequestParam String q) {
        return studentService.search(q);
    }

    @Operation(summary = "Студенти з хоча б одним неоплаченим курсом")
    @GetMapping("/unpaid")
    public List<StudentResponse> unpaid() {
        return studentService.findUnpaid();
    }

    @Operation(summary = "Топ-N студентів за найвищим GPA")
    @GetMapping("/top")
    public List<StudentResponse> top(@RequestParam(defaultValue = "5") int n) {
        return studentService.findTopByGpa(n);
    }

    @Operation(summary = "Транскрипт студента з GPA")
    @GetMapping("/{id}/transcript")
    public TranscriptResponse getTranscript(@PathVariable Long id) {
        return enrollmentService.getTranscript(id);
    }
}
