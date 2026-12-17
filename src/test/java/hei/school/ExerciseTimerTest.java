package hei.school;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

class ExerciseTimerTest {

	private final LocalDateTime startedAt = LocalDateTime.of(2026, 12, 17, 9, 0);

	private final GradeRules gradeRules = new GradeRules();

	@Test
	void acceptsSubmissionBeforeAndAtExpirationButRejectsAfter() {
		SubmissionWindow window = new SubmissionWindow(null, 30);
		assertFalse(window.isTimeOver(startedAt, startedAt.plusMinutes(29)));
		assertFalse(window.isTimeOver(startedAt, startedAt.plusMinutes(30)));
		assertTrue(window.isTimeOver(startedAt, startedAt.plusMinutes(31)));
	}

	@Test
	void exercisesWithoutDurationHaveNoTimer() {
		assertFalse(new SubmissionWindow(startedAt.toLocalDate(), null).isTimeOver(startedAt, startedAt.plusYears(1)));
	}

	@Test
	void anySubmissionAfterMidnightStartsTheLatePenalty() {
		SubmissionWindow window = new SubmissionWindow(startedAt.toLocalDate(), null);
		LocalDateTime firstSecondLate = startedAt.toLocalDate().plusDays(1).atStartOfDay().plusSeconds(1);

		assertEquals(1, window.daysLate(firstSecondLate));
		assertTrue(window.isLate(firstSecondLate));
	}

	@Test
	void timedExerciseStillUsesDeadlineForLatePenalty() {
		BigDecimal grade = gradeRules.penalizedGrade(new BigDecimal("16"), new BigDecimal("20"),
				new SubmissionWindow(startedAt.toLocalDate().minusDays(3), 30), LocalDateTime.of(2026, 12, 17, 10, 0));

		assertEquals(new BigDecimal("11.2"), grade);
	}

}