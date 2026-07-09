package ua.university.sms.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.university.sms.model.enums.StudentStatus;

/** DTO для сутності Student. */
public final class StudentDtos {

    private StudentDtos() {
    }

    public record StudentRequest(
            @NotBlank @Size(min = 2, max = 50) String firstName,
            @NotBlank @Size(min = 2, max = 50) String lastName,
            @NotBlank @Email String email,
            @NotNull @Min(1990) @Max(2100) Integer enrollmentYear,
            @NotNull StudentStatus status
    ) {
    }

    public record StudentResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            Integer enrollmentYear,
            StudentStatus status
    ) {
    }
}
