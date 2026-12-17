package hei.school.application;

public class ApplicationException extends RuntimeException {

	private final FailureType failureType;

	public ApplicationException(FailureType failureType, String message) {
		super(message);
		this.failureType = failureType;
	}

	public FailureType getFailureType() {
		return failureType;
	}

}