package ua.university.sms.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import ua.university.sms.model.enums.Grade;

/** DTO для зарахування, оцінки, оплати та транскрипту. */
public final class EnrollmentDtos {

    private EnrollmentDtos() {
    }

    public record EnrollmentRequest(
            @NotNull Long studentId,
            @NotNull Long courseId,
            @NotNull @Min(1) @Max(2) Integer semester,
            @NotNull @Min(2000) Integer year,
            Boolean paid
    ) {
    }

    public record EnrollmentResponse(
            Long id,
            Long studentId,
            String studentName,
            Long courseId,
            String courseName,
            Integer credits,
            Integer semester,
            Integer year,
            Boolean paid,
            Grade grade
    ) {
    }

    public record GradeUpdateRequest(@NotNull Grade grade) {
    }

    public record PaidUpdateRequest(@NotNull Boolean paid) {
    }

    public record TranscriptItem(
            String courseName,
            Integer credits,
            Integer semester,
            Integer year,
            Grade grade
    ) {
    }

    public record TranscriptResponse(
            Long studentId,
            String fullName,
            String email,
            java.util.List<TranscriptItem> items,
            Double gpa
    ) {
    }

    public record GpaResponse(Double gpa) {
    }
}
