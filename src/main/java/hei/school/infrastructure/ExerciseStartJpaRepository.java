package hei.school.infrastructure;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import hei.school.ExerciseStart;
import hei.school.ExerciseStartId;

public interface ExerciseStartJpaRepository extends JpaRepository<ExerciseStart, ExerciseStartId> {

	@Query("select exerciseStart from ExerciseStart exerciseStart where exerciseStart.id.studentId = :studentId")
	List<ExerciseStart> findAllByStudentId(@Param("studentId") Long studentId);

	@Modifying
	@Query(value = "INSERT INTO exercise_start (exercise_id, student_id, started_at) "
			+ "VALUES (:exerciseId, :studentId, :startedAt) " + "ON CONFLICT (exercise_id, student_id) DO NOTHING",
			nativeQuery = true)
	int insertIfAbsent(@Param("exerciseId") Long exerciseId, @Param("studentId") Long studentId,
			@Param("startedAt") LocalDateTime startedAt);

}