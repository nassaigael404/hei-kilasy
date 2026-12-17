package hei.school.application;

import java.time.LocalDateTime;

public record ExerciseStartReceipt(long exerciseId, long studentId, LocalDateTime startedAt, Integer durationMinutes,
		LocalDateTime endsAt, boolean created) {
}