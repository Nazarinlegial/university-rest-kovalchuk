package ua.university.sms.util;

import org.junit.jupiter.api.Test;
import ua.university.sms.model.entity.Course;
import ua.university.sms.model.entity.Enrollment;
import ua.university.sms.model.enums.Grade;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Юніт-тести обчислення зваженого GPA. */
class GpaCalculatorTest {

    @Test
    void emptyEnrollments_returnsZero() {
        assertEquals(0.0, GpaCalculator.weighted(List.of()));
    }

    @Test
    void enrollmentsWithoutGrade_areIgnored() {
        Enrollment e = enrollment(null, 3);
        assertEquals(0.0, GpaCalculator.weighted(List.of(e)));
    }

    @Test
    void singleGrade_equalsGradePoint() {
        assertEquals(4.0, GpaCalculator.weighted(List.of(enrollment(Grade.A, 3))));
        assertEquals(3.0, GpaCalculator.weighted(List.of(enrollment(Grade.B, 5))));
    }

    @Test
    void weightedByCredits() {
        // A (4.0, 3 кредити) + B (3.0, 1 кредит) = (4·3 + 3·1) / (3+1) = 15 / 4 = 3.75
        List<Enrollment> enrollments = List.of(enrollment(Grade.A, 3), enrollment(Grade.B, 1));
        assertEquals(3.75, GpaCalculator.weighted(enrollments));
    }

    @Test
    void failingGrade_isCounted() {
        // F (0.0, 2) + A (4.0, 2) = 8 / 4 = 2.0
        List<Enrollment> enrollments = List.of(enrollment(Grade.F, 2), enrollment(Grade.A, 2));
        assertEquals(2.0, GpaCalculator.weighted(enrollments));
    }

    private Enrollment enrollment(Grade grade, int credits) {
        Course course = new Course();
        course.setCredits(credits);
        Enrollment e = new Enrollment();
        e.setCourse(course);
        e.setGrade(grade);
        return e;
    }
}
