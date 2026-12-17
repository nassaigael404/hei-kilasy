package hei.school.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class GradeRulesTest {

	private final LocalDate deadline = LocalDate.of(2026, 11, 10);

	private final BigDecimal sixteen = new BigDecimal("16");

	private final BigDecimal twenty = new BigDecimal("20");

	private final GradeRules gradeRules = new GradeRules();

	private BigDecimal grade(BigDecimal raw, BigDecimal max, LocalDateTime submittedAt) {
		return gradeRules.penalizedGrade(raw, max, new SubmissionWindow(deadline, null), submittedAt);
	}

	@Test
	void onTimeIsNotPenalized() {
		assertEquals(new BigDecimal("16.0"), grade(sixteen, twenty, LocalDateTime.of(2026, 11, 10, 23, 59)));
		assertFalse(new SubmissionWindow(deadline, null).isLate(LocalDateTime.of(2026, 11, 10, 23, 59)));
	}

	@Test
	void twoHoursLateIsOneStartedDay() {
		LocalDateTime submittedAt = LocalDateTime.of(2026, 11, 11, 2, 0);
		assertTrue(new SubmissionWindow(deadline, null).isLate(submittedAt));
		assertEquals(new BigDecimal("14.4"), grade(sixteen, twenty, submittedAt));
	}

	@Test
	void threeDaysLate() {
		assertEquals(new BigDecimal("11.2"), grade(sixteen, twenty, LocalDateTime.of(2026, 11, 13, 10, 0)));
	}

	@Test
	void penaltyIsCappedAtFiftyPercent() {
		assertEquals(new BigDecimal("8.0"), grade(sixteen, twenty, LocalDateTime.of(2026, 11, 18, 15, 0)));
		assertEquals(new BigDecimal("8.0"), grade(sixteen, twenty, LocalDateTime.of(2027, 3, 1, 0, 0)));
	}

	@Test
	void gradeIsConvertedToTwentyThenRoundedOnce() {
		assertEquals(new BigDecimal("13.8"),
				grade(new BigDecimal("27.5"), new BigDecimal("40"), LocalDateTime.of(2026, 11, 10, 8, 0)));
		assertEquals(new BigDecimal("13.9"),
				grade(new BigDecimal("7.7"), new BigDecimal("10"), LocalDateTime.of(2026, 11, 11, 8, 40)));
	}

	@Test
	void gradeIsNeverNegative() {
		assertEquals(new BigDecimal("0.0"), grade(BigDecimal.ZERO, twenty, LocalDateTime.of(2027, 3, 1, 0, 0)));
		assertEquals(new BigDecimal("0.0"), grade(new BigDecimal("-1"), twenty, LocalDateTime.of(2027, 3, 1, 0, 0)));
	}

}
