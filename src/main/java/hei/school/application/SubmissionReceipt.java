package hei.school.application;

import java.time.LocalDateTime;

public record SubmissionReceipt(long id, LocalDateTime submittedAt, boolean late) {
}