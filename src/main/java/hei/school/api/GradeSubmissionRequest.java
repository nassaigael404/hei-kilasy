package hei.school.api;

import java.math.BigDecimal;

public record GradeSubmissionRequest(BigDecimal points, String feedback) {
}