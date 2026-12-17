package hei.school;

import java.time.LocalDateTime;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise_start")
@Getter
@Setter
@NoArgsConstructor
public class ExerciseStart {

	@EmbeddedId
	private ExerciseStartId id;

	private LocalDateTime startedAt;

	public ExerciseStart(ExerciseStartId id, LocalDateTime startedAt) {
		this.id = id;
		this.startedAt = startedAt;
	}

}