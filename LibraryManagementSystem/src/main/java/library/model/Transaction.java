package library.model;

import java.time.LocalDate;

/** One issue/return record. */
public class Transaction {
    public enum Status { ISSUED, RETURNED }

    private final String id;
    private final String isbn;
    private final String memberId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;     // null until returned
    private double fine;
    private Status status;

    public Transaction(String id, String isbn, String memberId, LocalDate issueDate, LocalDate dueDate,
                       LocalDate returnDate, double fine, Status status) {
        this.id = id;
        this.isbn = isbn;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }
    public Status getStatus() { return status; }

    /** Still out and past its due date. */
    public boolean isOverdue() {
        return status == Status.ISSUED && dueDate.isBefore(LocalDate.now());
    }

    public void markReturned(LocalDate date, double fine) {
        this.returnDate = date;
        this.fine = fine;
        this.status = Status.RETURNED;
    }
}
