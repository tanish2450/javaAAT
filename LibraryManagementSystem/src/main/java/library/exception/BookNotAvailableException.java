package library.exception;

/** Thrown when every copy of a book is already issued. */
public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("No copies of \"" + title + "\" are currently available.");
    }
}
