package hei.school.infrastructure;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import hei.school.Student;

public interface StudentJpaRepository extends JpaRepository<Student, Long> {

	List<Student> findAllByOrderByFullNameAsc();

}