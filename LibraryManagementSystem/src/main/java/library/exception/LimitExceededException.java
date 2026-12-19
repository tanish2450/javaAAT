package library.exception;

/** Thrown when a member tries to borrow more books than allowed. */
public class LimitExceededException extends LibraryException {
    public LimitExceededException(String name, int limit) {
        super(name + " has already borrowed the maximum of " + limit + " books.");
    }
}
