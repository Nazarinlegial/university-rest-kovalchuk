package ua.university.sms.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTO для сутності Course. */
public final class CourseDtos {

    private CourseDtos() {
    }

    public record CourseRequest(
            @NotBlank @Size(min = 2, max = 200) String name,
            @NotNull @Min(1) @Max(10) Integer credits,
            @Size(max = 2000) String description,
            @NotNull Long teacherId
    ) {
    }

    public record CourseResponse(
            Long id,
            String name,
            Integer credits,
            String description,
            Long teacherId,
            String teacherName
    ) {
    }
}
