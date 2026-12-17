package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.infrastructure.ExerciseJpaRepository;
import hei.school.infrastructure.ExerciseStartJpaRepository;
import hei.school.infrastructure.StudentJpaRepository;
import hei.school.infrastructure.SubmissionJpaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GradeReport {

	private final StudentJpaRepository students;

	private final ExerciseJpaRepository exercises;

	private final SubmissionJpaRepository submissions;

	private final ExerciseStartJpaRepository starts;

	private final GradeRules gradeRules;

	@Transactional(readOnly = true)
	public Optional<Map<String, Object>> build(long studentId) {
		Optional<Student> foundStudent = students.findById(studentId);
		if (foundStudent.isEmpty()) {
			return Optional.empty();
		}
		Student student = foundStudent.get();
		Map<Long, Submission> submissionsByExercise = new HashMap<>();
		for (Submission submission : submissions.findByStudent_Id(studentId)) {
			submissionsByExercise.put(submission.getExercise().getId(), submission);
		}
		Map<Long, ExerciseStart> startsByExercise = new HashMap<>();
		for (ExerciseStart start : starts.findAllByStudentId(studentId)) {
			startsByExercise.put(start.getId().getExerciseId(), start);
		}

		List<Map<String, Object>> lines = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		int graded = 0;
		for (Exercise exercise : exercises.findAllByOrderByDeadlineAsc()) {
			Map<String, Object> line = new LinkedHashMap<>();
			SubmissionWindow window = exercise.window();
			line.put("exercise", exercise.getTitle());
			line.put("deadline", window.deadline());
			if (window.isTimed()) {
				line.put("durationMinutes", window.durationMinutes());
			}

			Submission submission = submissionsByExercise.get(exercise.getId());
			if (submission == null) {
				if (window.hasDeadline() && window.deadline().isBefore(LocalDate.now())) {
					line.put("status", "NON RENDU");
				}
				else {
					line.put("status", "À RENDRE");
				}
				line.put("grade", null);
			}
			else {
				LocalDateTime submittedAt = submission.getSubmittedAt();
				line.put("submittedAt", submittedAt);
				line.put("late", window.isLate(submittedAt));
				ExerciseStart exerciseStart = startsByExercise.get(exercise.getId());
				if (window.isTimed() && exerciseStart != null) {
					LocalDateTime startedAt = exerciseStart.getStartedAt();
					line.put("timeUsedMinutes", java.time.Duration.between(startedAt, submittedAt).toMinutes());
				}
				if (submission.getRawPoints() == null) {
					line.put("status", "EN ATTENTE DE CORRECTION");
					line.put("grade", null);
				}
				else {
					BigDecimal grade = gradeRules.penalizedGrade(submission.getRawPoints(), exercise.getMaxPoints(),
							window, submittedAt);
					line.put("status", "CORRIGÉ");
					line.put("grade", grade);
					line.put("feedback", submission.getFeedback());
					total = total.add(grade);
					graded++;
				}
			}
			lines.add(line);
		}

		Map<String, Object> report = new LinkedHashMap<>();
		report.put("reference", student.getReference());
		report.put("student", student.getFullName());
		report.put("email", student.getEmail());
		report.put("cohort", student.getCohort());
		report.put("exercises", lines);
		report.put("average", graded == 0 ? null : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
		return Optional.of(report);
	}

}
