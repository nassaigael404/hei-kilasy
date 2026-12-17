package hei.school;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class ExerciseStartId implements Serializable {

	private Long exerciseId;

	private Long studentId;

	public ExerciseStartId(Long exerciseId, Long studentId) {
		this.exerciseId = exerciseId;
		this.studentId = studentId;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof ExerciseStartId that)) {
			return false;
		}
		return Objects.equals(exerciseId, that.exerciseId) && Objects.equals(studentId, that.studentId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(exerciseId, studentId);
	}

}