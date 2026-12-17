package hei.school.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Business rules for grading: the only place where a grade is computed. Pure Java: no
 * framework or persistence dependency, so it can be tested alone.
 */
public class GradeRules {

	private final BigDecimal gradeScale = new BigDecimal("20");

	private final BigDecimal penaltyPerDay = new BigDecimal("0.10");

	private final BigDecimal maxPenalty = new BigDecimal("0.50");

	private final BigDecimal minGrade = BigDecimal.ZERO.setScale(1);

	/** -10 % per started day of delay, capped at -50 %. */
	public BigDecimal penaltyRate(long daysLate) {
		return penaltyPerDay.multiply(BigDecimal.valueOf(Math.max(0, daysLate))).min(maxPenalty);
	}

	/** Grade out of 20 after the late penalty, rounded once (half up) to one decimal. */
	public BigDecimal penalizedGrade(BigDecimal rawPoints, BigDecimal maxPoints, SubmissionWindow window,
			LocalDateTime submittedAt) {
		if (maxPoints.signum() <= 0) {
			throw new IllegalArgumentException("The maximum points must be positive");
		}
		BigDecimal kept = BigDecimal.ONE.subtract(penaltyRate(window.daysLate(submittedAt)));
		return rawPoints.multiply(gradeScale).multiply(kept).divide(maxPoints, 1, RoundingMode.HALF_UP).max(minGrade);
	}

}
