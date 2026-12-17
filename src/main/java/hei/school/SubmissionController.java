package hei.school;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.api.GradeSubmissionRequest;
import hei.school.api.SubmitExerciseRequest;
import hei.school.application.GradeReceipt;
import hei.school.application.SubmissionReceipt;
import hei.school.application.SubmissionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SubmissionController {

	private final SubmissionService submissions;

	@PostMapping("/exercises/{id}/submissions")
	public ResponseEntity<?> submit(@PathVariable long id, @RequestBody SubmitExerciseRequest request) {
		SubmissionReceipt receipt = submissions.submit(id, request);
		Map<String, Object> result = new HashMap<>();
		result.put("id", receipt.id());
		result.put("submittedAt", receipt.submittedAt());
		result.put("late", receipt.late());
		result.put("message", receipt.late() ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
		return ResponseEntity.status(201).body(result);
	}

	@GetMapping("/submissions/{id}")
	public ResponseEntity<?> get(@PathVariable long id) {
		Optional<Map<String, Object>> detail = submissions.findDetails(id);
		if (detail.isEmpty()) {
			return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
		}
		return ResponseEntity.ok(detail.get());
	}

	@PutMapping("/submissions/{id}/grade")
	public ResponseEntity<?> grade(@PathVariable long id, @RequestBody GradeSubmissionRequest request) {
		GradeReceipt receipt = submissions.grade(id, request);
		Map<String, Object> result = new HashMap<>();
		result.put("id", receipt.id());
		result.put("rawPoints", receipt.rawPoints().doubleValue());
		result.put("maxPoints", receipt.maxPoints().doubleValue());
		result.put("grade", receipt.grade().doubleValue());
		result.put("late", receipt.late());
		result.put("feedback", receipt.feedback());
		return ResponseEntity.ok(result);
	}

}
