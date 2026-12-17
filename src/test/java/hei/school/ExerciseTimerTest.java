package hei.school;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ExerciseTimerTest {

    private static final LocalDateTime STARTED_AT = LocalDateTime.of(2026, 12, 17, 9, 0);

    @Test
    void acceptsSubmissionBeforeAndAtExpirationButRejectsAfter() {
        assertFalse(Exercise.isTimeOver(STARTED_AT, STARTED_AT.plusMinutes(29), 30));
        assertFalse(Exercise.isTimeOver(STARTED_AT, STARTED_AT.plusMinutes(30), 30));
        assertTrue(Exercise.isTimeOver(STARTED_AT, STARTED_AT.plusMinutes(31), 30));
    }

    @Test
    void exercisesWithoutDurationHaveNoTimer() {
        assertFalse(Exercise.isTimeOver(STARTED_AT, STARTED_AT.plusYears(1), null));
    }

    @Test
    void timedExerciseStillUsesDeadlineForLatePenalty() {
        BigDecimal grade = Exercise.calculateGrade(new BigDecimal("16"), new BigDecimal("20"),
                LocalDate.of(2026, 12, 14), LocalDateTime.of(2026, 12, 17, 10, 0));

        assertEquals(new BigDecimal("11.2"), grade);
    }
}