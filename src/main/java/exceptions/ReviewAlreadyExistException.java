package exceptions;

public class ReviewAlreadyExistException extends Exception {
	private static final long serialVersionUID = 1L;

	public ReviewAlreadyExistException(String msg) {
		super(msg);
	}
}