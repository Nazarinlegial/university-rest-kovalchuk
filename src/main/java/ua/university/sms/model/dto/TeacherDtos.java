package ua.university.sms.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import ua.university.sms.model.enums.TeacherPosition;

import java.time.LocalDate;

/** DTO для сутності Teacher. */
public final class TeacherDtos {

    private TeacherDtos() {
    }

    public record TeacherRequest(
            @NotBlank @Size(min = 2, max = 50) String firstName,
            @NotBlank @Size(min = 2, max = 50) String lastName,
            @NotBlank @Email String email,
            @Past LocalDate dateOfBirth,
            @NotNull TeacherPosition position
    ) {
    }

    public record TeacherResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            LocalDate dateOfBirth,
            TeacherPosition position
    ) {
    }
}
