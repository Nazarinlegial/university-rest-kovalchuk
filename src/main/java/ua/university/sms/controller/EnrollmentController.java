package ua.university.sms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ua.university.sms.model.dto.EnrollmentDtos.EnrollmentRequest;
import ua.university.sms.model.dto.EnrollmentDtos.EnrollmentResponse;
import ua.university.sms.model.dto.EnrollmentDtos.GradeUpdateRequest;
import ua.university.sms.model.dto.EnrollmentDtos.PaidUpdateRequest;
import ua.university.sms.service.EnrollmentService;

@Tag(name = "Enrollments", description = "Зарахування, оцінки, оплата, транскрипти")
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @Operation(summary = "Зарахувати студента на курс")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse create(@Valid @RequestBody EnrollmentRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Виставити оцінку за зарахування")
    @PutMapping("/{id}/grade")
    public EnrollmentResponse setGrade(@PathVariable Long id,
                                       @Valid @RequestBody GradeUpdateRequest request) {
        return service.setGrade(id, request.grade());
    }

    @Operation(summary = "Позначити оплату за зарахування")
    @PutMapping("/{id}/paid")
    public EnrollmentResponse setPaid(@PathVariable Long id,
                                      @Valid @RequestBody PaidUpdateRequest request) {
        return service.setPaid(id, request.paid());
    }
}
