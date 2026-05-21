package shelftrack.service.exception;

public class DeleteRestrictedException extends RuntimeException {

    public DeleteRestrictedException(String message) {
        super(message);
    }
}
