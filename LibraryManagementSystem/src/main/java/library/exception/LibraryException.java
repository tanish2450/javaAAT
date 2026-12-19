package library.exception;

/** Base user-defined (checked) exception for all library errors. */
public class LibraryException extends Exception {
    public LibraryException(String message) { super(message); }
    public LibraryException(String message, Throwable cause) { super(message, cause); }
}
