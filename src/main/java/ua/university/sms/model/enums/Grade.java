package ua.university.sms.model.enums;

/** Оцінка за курсом та її числовий еквівалент для обчислення GPA. */
public enum Grade {

    A(4.0),
    B(3.0),
    C(2.0),
    D(1.0),
    F(0.0);

    private final double gradePoint;

    Grade(double gradePoint) {
        this.gradePoint = gradePoint;
    }

    public double getGradePoint() {
        return gradePoint;
    }
}
