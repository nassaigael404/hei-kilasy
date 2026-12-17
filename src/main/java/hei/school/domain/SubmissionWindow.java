package hei.school.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * When an exercise can be submitted: an optional deadline (a day, valid until its end),
 * an optional time limit in minutes counted from the moment the student starts, or both.
 * All the rules about time live here, instead of being spread over every class reading a
 * date.
 */
public record SubmissionWindow(LocalDate deadline, Integer durationMinutes) {

	public SubmissionWindow {
		if (deadline == null && durationMinutes == null) {
			throw new IllegalArgumentException("A deadline, a duration, or both are required");
		}
		if (durationMinutes != null && durationMinutes <= 0) {
			throw new IllegalArgumentException("The duration must be positive");
		}
	}

	public boolean hasDeadline() {
		return deadline != null;
	}

	public boolean isTimed() {
		return durationMinutes != null;
	}

	/**
	 * Number of started days after the end of the deadline day, 0 when on time or without
	 * deadline.
	 */
	public long daysLate(LocalDateTime submittedAt) {
		if (deadline == null) {
			return 0;
		}
		Duration delay = Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt);
		if (delay.isNegative() || delay.isZero()) {
			return 0;
		}
		long fullDays = delay.toDays();
		Duration remainder = delay.minusDays(fullDays);
		return fullDays + (remainder.isZero() ? 0 : 1);
	}

	public boolean isLate(LocalDateTime submittedAt) {
		return daysLate(submittedAt) > 0;
	}

	/**
	 * True when the time limit is over (always false for an exercise without duration).
	 */
	public boolean isTimeOver(LocalDateTime startedAt, LocalDateTime now) {
		return durationMinutes != null && now.isAfter(startedAt.plusMinutes(durationMinutes));
	}

	public LocalDateTime endsAt(LocalDateTime startedAt) {
		return startedAt.plusMinutes(durationMinutes);
	}
}
