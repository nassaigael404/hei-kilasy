package hei.school;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.GradeCsvService;
import lombok.RequiredArgsConstructor;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
@RequiredArgsConstructor
public class CsvExport {

	private final GradeCsvService gradeCsvService;

	@GetMapping("/exports/grades.csv")
	public ResponseEntity<String> export() {
		return ResponseEntity.ok()
			.header("Content-Type", "text/csv; charset=UTF-8")
			.header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
			.body(gradeCsvService.export());
	}

}
