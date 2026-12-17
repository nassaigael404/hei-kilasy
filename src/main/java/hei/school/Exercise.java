package hei.school;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import hei.school.domain.SubmissionWindow;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise")
@Getter
@Setter
@NoArgsConstructor
public class Exercise {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "teacher_id", nullable = false)
	private Long teacherId;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "max_points", nullable = false, precision = 5, scale = 2)
	private BigDecimal maxPoints;

	private LocalDate deadline;

	@Column(name = "duration_minutes")
	private Integer durationMinutes;

	public SubmissionWindow window() {
		return new SubmissionWindow(deadline, durationMinutes);
	}

}
