package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Exercise {

    private Long id;
    private Long teacherId;
    private String title;
    private String description;
    private double maxPoints;
    private LocalDate deadline;
    private Integer durationMinutes;

    public static BigDecimal calculateGrade(BigDecimal rawPoints, BigDecimal maxPoints, LocalDate deadline,
            LocalDateTime submittedAt) {
        long daysLate = deadline == null || !submittedAt.toLocalDate().isAfter(deadline)
                ? 0
                : ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate());
        BigDecimal penalty = BigDecimal.valueOf(Math.min(daysLate, 5), 1);
        BigDecimal grade = rawPoints.multiply(BigDecimal.valueOf(20))
                .multiply(BigDecimal.ONE.subtract(penalty))
                .divide(maxPoints, 1, RoundingMode.HALF_UP);
        return grade.max(BigDecimal.ZERO);
    }

    public static boolean isTimeOver(LocalDateTime startedAt, LocalDateTime submittedAt, Integer durationMinutes) {
        return durationMinutes != null && submittedAt.isAfter(startedAt.plusMinutes(durationMinutes));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(double maxPoints) {
        this.maxPoints = maxPoints;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
