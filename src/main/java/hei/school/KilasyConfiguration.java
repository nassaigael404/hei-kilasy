package hei.school;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import hei.school.domain.GradeRules;

@Configuration
public class KilasyConfiguration {

	@Bean
	public GradeRules gradeRules() {
		return new GradeRules();
	}

}