package hei.school.application;

import java.math.BigDecimal;

public record GradeReceipt(long id, BigDecimal rawPoints, BigDecimal maxPoints, BigDecimal grade, boolean late,
		String feedback) {
}