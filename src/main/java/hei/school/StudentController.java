package hei.school;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.StudentService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StudentController {

	private final StudentService students;

	private final GradeReport gradeReport;

	@GetMapping("/students")
	public List<Map<String, Object>> list() {
		return students.findAll();
	}

	@GetMapping("/students/{id}/transcript")
	public ResponseEntity<?> transcript(@PathVariable long id) {
		Optional<Map<String, Object>> report = gradeReport.build(id);
		if (report.isEmpty()) {
			return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
		}
		return ResponseEntity.ok(report.get());
	}

}
