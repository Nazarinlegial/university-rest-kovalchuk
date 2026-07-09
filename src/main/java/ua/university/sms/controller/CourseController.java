package ua.university.sms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ua.university.sms.model.dto.CourseDtos.CourseRequest;
import ua.university.sms.model.dto.CourseDtos.CourseResponse;
import ua.university.sms.model.dto.EnrollmentDtos.GpaResponse;
import ua.university.sms.service.CourseService;
import ua.university.sms.service.EnrollmentService;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "CRUD, фільтрація, середній GPA по курсу")
public class CourseController {

    private final CourseService service;
    private final EnrollmentService enrollmentService;

    public CourseController(CourseService service, EnrollmentService enrollmentService) {
        this.service = service;
        this.enrollmentService = enrollmentService;
    }

    @Operation(summary = "Список курсів з опціональною фільтрацією (?teacherId=&credits=)")
    @GetMapping
    public List<CourseResponse> getAll(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer credits) {
        return service.findByFilters(teacherId, credits);
    }

    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Видалити курс")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "Середній GPA по курсу (з фільтром ?year=&semester=)")
    @GetMapping("/{id}/gpa")
    public GpaResponse courseGpa(@PathVariable Long id,
                                 @RequestParam(required = false) Integer year,
                                 @RequestParam(required = false) Integer semester) {
        return enrollmentService.getCourseGpa(id, year, semester);
    }
}
