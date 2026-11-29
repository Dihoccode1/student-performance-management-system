package com.studentmanagement.module.Grade.validation;

import com.studentmanagement.module.Grade.model.Grade;
import com.studentmanagement.module.Student.validation.StudentValidator;

import java.math.BigDecimal;

public class GradeValidator {
    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = BigDecimal.TEN;
    private static final int MAX_DECIMAL_PLACES = 2;

    public static boolean isValidScore(BigDecimal score) {
        if (score == null) return false;
        try {
            boolean inRange = score.compareTo(MIN_SCORE) >= 0 && score.compareTo(MAX_SCORE) <= 10;
            boolean validDecimalPlaces = score.stripTrailingZeros().scale() <= MAX_DECIMAL_PLACES;
            return inRange && validDecimalPlaces;
        } catch (RuntimeException e) {
            throw new IllegalStateException("Lỗi hệ thống" + e.getMessage());
        }
    }

    public static boolean isValidScore(String score) {
        if (score == null || score.isBlank()) return false;
        try {
            BigDecimal rawScore = new BigDecimal(score.strip());
            return isValidScore(rawScore);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Lỗi hệ thống" + e.getMessage());
        }
    }

    public static boolean isValidGrade(Grade grade) {
        if (grade == null) return false;
        return StudentValidator.isValidStudentId(grade.studentId()) & isValidScore(grade.score()) && isValidSubjectCode(grade.subjectCode());
    }

    public static boolean isValidSubjectCode(String subjectCode) {
        return subjectCode != null && !subjectCode.isBlank() && subjectCode.strip().length() <= 20;
    }
}
