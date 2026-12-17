package hei.school.infrastructure;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import hei.school.Submission;

public interface SubmissionJpaRepository extends JpaRepository<Submission, Long> {

	boolean existsByExercise_IdAndStudent_Id(Long exerciseId, Long studentId);

	@EntityGraph(attributePaths = "exercise")
	List<Submission> findByStudent_Id(Long studentId);

	@EntityGraph(attributePaths = { "exercise", "student" })
	@Query("select submission from Submission submission where submission.id = :id")
	Optional<Submission> findWithDetailsById(@Param("id") Long id);

	@EntityGraph(attributePaths = { "exercise", "student" })
	@Query("select submission from Submission submission order by submission.student.fullName, submission.exercise.deadline")
	List<Submission> findAllForGradeExport();

}