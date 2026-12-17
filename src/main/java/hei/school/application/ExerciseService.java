package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.Exercise;
import hei.school.ExerciseStart;
import hei.school.ExerciseStartId;
import hei.school.api.CreateExerciseRequest;
import hei.school.infrastructure.ExerciseJpaRepository;
import hei.school.infrastructure.ExerciseStartJpaRepository;
import hei.school.infrastructure.StudentJpaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExerciseService {

	private final ExerciseJpaRepository exercises;

	private final StudentJpaRepository students;

	private final ExerciseStartJpaRepository starts;

	public List<Exercise> findAll() {
		return exercises.findAllByOrderByDeadlineAsc();
	}

	public Optional<Exercise> findById(long id) {
		return exercises.findById(id);
	}

	public Exercise create(CreateExerciseRequest request) {
		validateCreateRequest(request);
		Exercise exercise = new Exercise();
		exercise.setTeacherId(request.teacherId() == null ? 1L : request.teacherId());
		exercise.setTitle(request.title().trim());
		exercise.setDescription(request.description());
		exercise.setMaxPoints(request.maxPoints() == null ? new BigDecimal("20") : request.maxPoints());
		exercise.setDeadline(request.deadline());
		exercise.setDurationMinutes(request.durationMinutes());
		return exercises.save(exercise);
	}

	@Transactional
	public ExerciseStartReceipt start(long exerciseId, long studentId) {
		Exercise exercise = exercises.findById(exerciseId)
			.orElseThrow(() -> new ApplicationException(FailureType.NOT_FOUND, "Exercice introuvable"));
		if (!exercise.window().isTimed()) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "Cet exercice n'est pas minuté");
		}
		if (!students.existsById(studentId)) {
			throw new ApplicationException(FailureType.NOT_FOUND, "Étudiant introuvable");
		}

		LocalDateTime requestedStart = LocalDateTime.now();
		boolean created = starts.insertIfAbsent(exerciseId, studentId, requestedStart) == 1;
		ExerciseStart existingStart = starts.findById(new ExerciseStartId(exerciseId, studentId))
			.orElseThrow(() -> new IllegalStateException("Le démarrage de l'exercice n'a pas été enregistré"));
		LocalDateTime startedAt = existingStart.getStartedAt();
		return new ExerciseStartReceipt(exerciseId, studentId, startedAt, exercise.getDurationMinutes(),
				exercise.window().endsAt(startedAt), created);
	}

	private void validateCreateRequest(CreateExerciseRequest request) {
		if (request == null || request.title() == null || request.title().isBlank()) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "Le titre est obligatoire");
		}
		if (request.deadline() == null && request.durationMinutes() == null) {
			throw new ApplicationException(FailureType.BAD_REQUEST,
					"Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
		}
		if (request.deadline() != null && request.deadline().isBefore(LocalDate.now())) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "L'échéance doit être dans le futur");
		}
		if (request.durationMinutes() != null && request.durationMinutes() <= 0) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "La durée doit être positive");
		}
		if (request.maxPoints() != null && request.maxPoints().signum() <= 0) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "Le barème doit être positif");
		}
	}

}