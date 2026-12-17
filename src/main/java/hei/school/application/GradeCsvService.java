package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.Exercise;
import hei.school.Student;
import hei.school.Submission;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.infrastructure.SubmissionJpaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GradeCsvService {

	private final SubmissionJpaRepository submissions;

	private final GradeRules gradeRules;

	private final DateTimeFormatter csvTimestampFormat = new DateTimeFormatterBuilder()
		.appendPattern("yyyy-MM-dd HH:mm:ss")
		.appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
		.toFormatter();

	@Transactional(readOnly = true)
	public String export() {
		List<Submission> rows = submissions.findAllForGradeExport();
		StringBuilder csv = new StringBuilder();
		csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
		for (Submission submission : rows) {
			Student student = submission.getStudent();
			Exercise exercise = submission.getExercise();
			SubmissionWindow window = exercise.window();
			LocalDateTime submittedAt = submission.getSubmittedAt();
			String grade = "";
			BigDecimal rawPoints = submission.getRawPoints();
			if (rawPoints != null) {
				grade = gradeRules.penalizedGrade(rawPoints, exercise.getMaxPoints(), window, submittedAt)
					.toPlainString()
					.replace('.', ',');
			}
			csv.append(student.getReference())
				.append(';')
				.append(student.getFullName())
				.append(';')
				.append(student.getEmail())
				.append(';')
				.append(student.getCohort())
				.append(';')
				.append(exercise.getTitle())
				.append(';')
				.append(window.hasDeadline() ? window.deadline() : "")
				.append(';')
				.append(submittedAt.format(csvTimestampFormat))
				.append(';')
				.append(window.isLate(submittedAt) ? "oui" : "non")
				.append(';')
				.append(grade)
				.append('\n');
		}
		return csv.toString();
	}

}