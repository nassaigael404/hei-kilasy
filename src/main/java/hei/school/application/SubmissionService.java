package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.Exercise;
import hei.school.ExerciseStart;
import hei.school.ExerciseStartId;
import hei.school.Student;
import hei.school.Submission;
import hei.school.api.GradeSubmissionRequest;
import hei.school.api.SubmitExerciseRequest;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.infrastructure.ExerciseJpaRepository;
import hei.school.infrastructure.ExerciseStartJpaRepository;
import hei.school.infrastructure.StudentJpaRepository;
import hei.school.infrastructure.SubmissionJpaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubmissionService {

	private final ExerciseJpaRepository exercises;

	private final StudentJpaRepository students;

	private final SubmissionJpaRepository submissions;

	private final ExerciseStartJpaRepository starts;

	private final GradeRules gradeRules;

	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	public SubmissionReceipt submit(long exerciseId, SubmitExerciseRequest request) {
		validateSubmissionRequest(request);
		Exercise exercise = exercises.findById(exerciseId)
			.orElseThrow(() -> new ApplicationException(FailureType.NOT_FOUND, "Exercice introuvable"));
		Student student = students.findById(request.studentId())
			.orElseThrow(() -> new ApplicationException(FailureType.NOT_FOUND, "Étudiant introuvable"));
		if (submissions.existsByExercise_IdAndStudent_Id(exerciseId, request.studentId())) {
			throw new ApplicationException(FailureType.CONFLICT, "Cet étudiant a déjà soumis cet exercice");
		}

		SubmissionWindow window = exercise.window();
		LocalDateTime now = LocalDateTime.now();
		if (window.isTimed()) {
			ExerciseStart start = starts.findById(new ExerciseStartId(exerciseId, request.studentId()))
				.orElseThrow(() -> new ApplicationException(FailureType.UNPROCESSABLE_ENTITY,
						"Cet exercice est minuté : démarrez-le avec POST /exercises/" + exerciseId
								+ "/start avant de soumettre"));
			if (window.isTimeOver(start.getStartedAt(), now)) {
				throw new ApplicationException(FailureType.UNPROCESSABLE_ENTITY, "Temps écoulé : l'exercice durait "
						+ window.durationMinutes() + " minutes et a été démarré à " + start.getStartedAt());
			}
		}

		Submission submission = new Submission();
		submission.setExercise(exercise);
		submission.setStudent(student);
		submission.setContent(request.content());
		submission.setRepoUrl(request.repoUrl());
		submission.setSubmittedAt(now);
		try {
			Submission saved = submissions.save(submission);
			return new SubmissionReceipt(saved.getId(), now, window.isLate(now));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ApplicationException(FailureType.CONFLICT, "Cet étudiant a déjà soumis cet exercice");
		}
	}

	@Transactional(readOnly = true)
	public Optional<Map<String, Object>> findDetails(long submissionId) {
		return submissions.findWithDetailsById(submissionId).map(submission -> {
			Exercise exercise = submission.getExercise();
			SubmissionWindow window = exercise.window();
			LocalDateTime submittedAt = submission.getSubmittedAt();
			Map<String, Object> result = new LinkedHashMap<>();
			result.put("id", submission.getId());
			result.put("exercise", exercise.getTitle());
			result.put("studentId", submission.getStudent().getId());
			result.put("content", submission.getContent());
			result.put("repoUrl", submission.getRepoUrl());
			result.put("submittedAt", submittedAt);
			result.put("late", window.isLate(submittedAt));
			if (submission.getRawPoints() != null) {
				result.put("rawPoints", submission.getRawPoints().doubleValue());
				result.put("grade",
						gradeRules
							.penalizedGrade(submission.getRawPoints(), exercise.getMaxPoints(), window, submittedAt)
							.doubleValue());
				result.put("feedback", submission.getFeedback());
			}
			return result;
		});
	}

	@Transactional
	public GradeReceipt grade(long submissionId, GradeSubmissionRequest request) {
		if (request == null || request.points() == null) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "points est obligatoire");
		}
		Submission submission = submissions.findWithDetailsById(submissionId)
			.orElseThrow(() -> new ApplicationException(FailureType.NOT_FOUND, "Soumission introuvable"));
		Exercise exercise = submission.getExercise();
		BigDecimal points = request.points();
		if (points.signum() < 0 || points.compareTo(exercise.getMaxPoints()) > 0) {
			throw new ApplicationException(FailureType.BAD_REQUEST,
					"Les points doivent être entre 0 et " + exercise.getMaxPoints().doubleValue());
		}

		submission.setRawPoints(points);
		submission.setFeedback(request.feedback());
		submission.setGradedAt(LocalDateTime.now());
		submissions.save(submission);

		SubmissionWindow window = exercise.window();
		BigDecimal grade = gradeRules.penalizedGrade(points, exercise.getMaxPoints(), window,
				submission.getSubmittedAt());
		eventPublisher
			.publishEvent(new GradePublished(submission.getStudent().getFullName(), submission.getStudent().getEmail(),
					submission.getStudent().getPhone(), exercise.getTitle(), grade.doubleValue(), request.feedback()));
		return new GradeReceipt(submission.getId(), points, exercise.getMaxPoints(), grade,
				window.isLate(submission.getSubmittedAt()), request.feedback());
	}

	private void validateSubmissionRequest(SubmitExerciseRequest request) {
		if (request == null || request.studentId() == null) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "studentId est obligatoire");
		}
		if ((request.content() == null || request.content().isBlank())
				&& (request.repoUrl() == null || request.repoUrl().isBlank())) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "Il faut du code ou un lien vers un dépôt GitHub");
		}
		if (request.repoUrl() != null && !request.repoUrl().isBlank()
				&& !request.repoUrl().startsWith("https://github.com/")) {
			throw new ApplicationException(FailureType.BAD_REQUEST, "Le lien doit pointer vers GitHub");
		}
	}

}