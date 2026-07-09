package ua.university.sms.util;

import ua.university.sms.model.entity.Enrollment;

import java.util.Collection;

/** Обчислення GPA (зваженого по кредитах) для зарахувань. */
public final class GpaCalculator {

    private GpaCalculator() {
    }

    public static double weighted(Collection<Enrollment> enrollments) {
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            if (e.getGrade() != null && e.getCourse() != null) {
                int credits = e.getCourse().getCredits();
                totalPoints += e.getGrade().getGradePoint() * credits;
                totalCredits += credits;
            }
        }
        if (totalCredits == 0) {
            return 0.0;
        }
        return Math.round((totalPoints / totalCredits) * 100.0) / 100.0;
    }
}
