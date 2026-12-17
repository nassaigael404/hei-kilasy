package hei.school.api;

public record SubmitExerciseRequest(Long studentId, String content, String repoUrl) {
}