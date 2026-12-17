package hei.school.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExerciseRequest(String title, String description, BigDecimal maxPoints, LocalDate deadline,
		Integer durationMinutes, Long teacherId) {
}