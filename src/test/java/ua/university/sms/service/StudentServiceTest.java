package ua.university.sms.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.StudentDtos.StudentRequest;
import ua.university.sms.model.dto.StudentDtos.StudentResponse;
import ua.university.sms.model.entity.Student;
import ua.university.sms.model.enums.StudentStatus;
import ua.university.sms.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Юніт-тести StudentService з замокованим репозиторієм. */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    private StudentRequest request() {
        return new StudentRequest("Іван", "Петренко", "ivan@example.com", 2024, StudentStatus.ACTIVE);
    }

    @Test
    void create_persistsAndReturnsResponse() {
        when(repository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        StudentResponse response = service.create(request());

        assertEquals(1L, response.id());
        assertEquals("Іван", response.firstName());
        assertEquals(StudentStatus.ACTIVE, response.status());
        verify(repository).save(any(Student.class));
    }

    @Test
    void getById_existing_returnsResponse() {
        Student student = new Student();
        student.setId(2L);
        student.setFirstName("Олена");
        student.setLastName("Коваль");
        student.setEmail("olena@example.com");
        student.setEnrollmentYear(2023);
        student.setStatus(StudentStatus.ACTIVE);
        when(repository.findById(2L)).thenReturn(Optional.of(student));

        StudentResponse response = service.getById(2L);

        assertEquals("Олена", response.firstName());
        assertEquals("olena@example.com", response.email());
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(5L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void delete_existing_callsRepository() {
        when(repository.existsById(5L)).thenReturn(true);

        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void findAll_mapsAllToResponses() {
        Student a = new Student();
        a.setId(1L);
        a.setFirstName("A");
        a.setLastName("X");
        a.setEmail("a@x.com");
        a.setEnrollmentYear(2024);
        a.setStatus(StudentStatus.ACTIVE);
        when(repository.findAll()).thenReturn(List.of(a));

        List<StudentResponse> all = service.findAll();

        assertEquals(1, all.size());
        assertEquals("a@x.com", all.get(0).email());
    }
}
