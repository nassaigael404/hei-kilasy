package hei.school.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.Student;
import hei.school.infrastructure.StudentJpaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

	private final StudentJpaRepository students;

	@Transactional(readOnly = true)
	public List<Map<String, Object>> findAll() {
		return students.findAllByOrderByFullNameAsc().stream().map(this::toResponse).toList();
	}

	private Map<String, Object> toResponse(Student student) {
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("id", student.getId());
		result.put("reference", student.getReference());
		result.put("full_name", student.getFullName());
		result.put("email", student.getEmail());
		result.put("phone", student.getPhone());
		result.put("cohort", student.getCohort());
		return result;
	}

}