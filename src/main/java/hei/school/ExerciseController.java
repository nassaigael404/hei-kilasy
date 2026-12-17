package hei.school;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.api.CreateExerciseRequest;
import hei.school.api.StartExerciseRequest;
import hei.school.application.ApplicationException;
import hei.school.application.ExerciseService;
import hei.school.application.ExerciseStartReceipt;
import hei.school.application.FailureType;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ExerciseController {

	private final ExerciseService exercises;

	@GetMapping("/exercises")
	public List<Exercise> list() {
		return exercises.findAll();
	}

	@GetMapping("/exercises/{id}")
	public ResponseEntity<?> get(@PathVariable long id) {
		Optional<Exercise> found = exercises.findById(id);
		if (found.isEmpty()) {
			return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
		}
		return ResponseEntity.ok(found.get());
	}

	@PostMapping("/exercises")
	public ResponseEntity<?> create(@RequestBody CreateExerciseRequest request) {
		Exercise exercise = exercises.create(request);
		Map<String, Object> result = new HashMap<>();
		result.put("id", exercise.getId());
		result.put("title", exercise.getTitle());
		result.put("maxPoints", exercise.getMaxPoints().doubleValue());
		result.put("deadline", exercise.getDeadline());
		result.put("durationMinutes", exercise.getDurationMinutes());
		return ResponseEntity.status(201).body(result);
	}

	@PostMapping("/exercises/{id}/start")
	public ResponseEntity<?> start(@PathVariable long id, @RequestBody StartExerciseRequest request) {
		if (request == null || request.studentId() == null) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "studentId est obligatoire");
		}
		ExerciseStartReceipt receipt = exercises.start(id, request.studentId());
		Map<String, Object> result = new HashMap<>();
		result.put("exerciseId", receipt.exerciseId());
		result.put("studentId", receipt.studentId());
		result.put("startedAt", receipt.startedAt());
		result.put("durationMinutes", receipt.durationMinutes());
		result.put("endsAt", receipt.endsAt());
		return ResponseEntity.status(receipt.created() ? 201 : 200).body(result);
	}

}
