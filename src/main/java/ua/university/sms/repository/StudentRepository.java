package ua.university.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.university.sms.model.entity.Student;
import ua.university.sms.model.enums.StudentStatus;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByStatus(StudentStatus status);

    List<Student> findByEnrollmentYear(Integer year);

    List<Student> findByStatusAndEnrollmentYear(StudentStatus status, Integer year);

    /** Пошук за частиною імені / прізвища / email (case-insensitive). */
    @Query("SELECT s FROM Student s " +
            "WHERE LOWER(s.firstName) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "   OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "   OR LOWER(s.email) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Student> search(@Param("q") String query);

    /** Студенти, які мають хоча б один неоплачений курс. */
    @Query("SELECT DISTINCT s FROM Student s JOIN s.enrollments e WHERE e.paid = false")
    List<Student> findStudentsWithUnpaidCourses();
}
