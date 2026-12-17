package hei.school.infrastructure;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import hei.school.Exercise;

public interface ExerciseJpaRepository extends JpaRepository<Exercise, Long> {

	List<Exercise> findAllByOrderByDeadlineAsc();

}