package library.service;

import library.dao.BookRepository;
import library.dao.MemberRepository;
import library.dao.TransactionRepository;
import library.exception.BookNotAvailableException;
import library.exception.LibraryException;
import library.exception.LimitExceededException;
import library.model.Book;
import library.model.Member;
import library.model.Transaction;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/** Business rules: issuing, returning, fines and CSV export. */
public class LibraryService {
    public static final double FINE_PER_DAY = 2.0;   // rupees per overdue day

    private final BookRepository books = new BookRepository();
    private final MemberRepository members = new MemberRepository();
    private final TransactionRepository transactions = new TransactionRepository();

    public BookRepository books() { return books; }
    public MemberRepository members() { return members; }
    public TransactionRepository transactions() { return transactions; }

    /** Numbers shown in the header of the main window. */
    public record Stats(int titles, int availableCopies, int members, long issued, long overdue) {}

    public Stats stats() {
        int available = 0;
        List<Book> all = books.findAll();
        for (Book b : all) available += b.getAvailableCopies();
        long issued = 0, overdue = 0;
        for (Transaction t : transactions.findAll()) {
            if (t.getStatus() == Transaction.Status.ISSUED) issued++;
            if (t.isOverdue()) overdue++;
        }
        return new Stats(all.size(), available, members.findAll().size(), issued, overdue);
    }

    public Transaction issueBook(String isbn, String memberId) throws LibraryException {
        Book book = books.findById(isbn).orElseThrow(() -> new LibraryException("No book with ISBN " + isbn + "."));
        Member member = members.findById(memberId).orElseThrow(() -> new LibraryException("No member with ID " + memberId + "."));

        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException(book.getTitle());
        }
        if (transactions.countActiveByMember(memberId) >= member.getType().getMaxBooks()) {
            throw new LimitExceededException(member.getName(), member.getType().getMaxBooks());
        }

        LocalDate today = LocalDate.now();
        Transaction t = new Transaction(UUID.randomUUID().toString().substring(0, 8), isbn, memberId,
                today, today.plusDays(member.getType().getLoanDays()), null, 0.0, Transaction.Status.ISSUED);
        transactions.add(t);
        books.adjustAvailable(isbn, -1);
        return t;
    }

    /** Returns the book and gives back the fine (0 if on time). */
    public double returnBook(String transactionId) throws LibraryException {
        Transaction t = transactions.findById(transactionId)
                .orElseThrow(() -> new LibraryException("Transaction not found."));
        if (t.getStatus() == Transaction.Status.RETURNED) {
            throw new LibraryException("This book has already been returned.");
        }
        LocalDate today = LocalDate.now();
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(t.getDueDate(), today));
        double fine = lateDays * FINE_PER_DAY;

        t.markReturned(today, fine);
        transactions.update(t);
        books.adjustAvailable(t.getIsbn(), +1);
        return fine;
    }

    /** Deleting a book or member is blocked while a copy is out. */
    public void deleteBook(String isbn) throws LibraryException {
        if (transactions.countActiveByBook(isbn) > 0) {
            throw new LibraryException("This book is currently issued and cannot be deleted.");
        }
        books.delete(isbn);
    }

    public void deleteMember(String memberId) throws LibraryException {
        if (transactions.countActiveByMember(memberId) > 0) {
            throw new LibraryException("This member still has books to return.");
        }
        members.delete(memberId);
    }

    /** File I/O: writes every transaction to a CSV file. */
    public int exportTransactions(Path file) throws LibraryException {
        int count = 0;
        try (BufferedWriter w = Files.newBufferedWriter(file)) {
            w.write("TransactionId,ISBN,MemberId,IssueDate,DueDate,ReturnDate,Fine,Status");
            w.newLine();
            for (Transaction t : transactions.findAll()) {
                w.write(String.join(",", t.getId(), t.getIsbn(), t.getMemberId(),
                        String.valueOf(t.getIssueDate()), String.valueOf(t.getDueDate()),
                        t.getReturnDate() == null ? "" : t.getReturnDate().toString(),
                        String.valueOf(t.getFine()), t.getStatus().name()));
                w.newLine();
                count++;
            }
        } catch (IOException e) {
            throw new LibraryException("Could not write the CSV file: " + e.getMessage(), e);
        }
        return count;
    }
}
