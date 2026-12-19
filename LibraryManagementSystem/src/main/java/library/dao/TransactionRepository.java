package library.dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import library.db.MongoConnection;
import library.exception.LibraryException;
import library.model.Transaction;
import org.bson.Document;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;

public class TransactionRepository implements Repository<Transaction, String> {
    private final MongoCollection<Document> txns = MongoConnection.getInstance().collection("transactions");

    private static Date toDate(LocalDate d) {
        return d == null ? null : Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date d) {
        return d == null ? null : d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Document toDocument(Transaction t) {
        return new Document("_id", t.getId())
                .append("isbn", t.getIsbn())
                .append("memberId", t.getMemberId())
                .append("issueDate", toDate(t.getIssueDate()))
                .append("dueDate", toDate(t.getDueDate()))
                .append("returnDate", toDate(t.getReturnDate()))
                .append("fine", t.getFine())
                .append("status", t.getStatus().name());
    }

    private Transaction fromDocument(Document d) {
        return new Transaction(d.getString("_id"), d.getString("isbn"), d.getString("memberId"),
                toLocalDate(d.getDate("issueDate")), toLocalDate(d.getDate("dueDate")),
                toLocalDate(d.getDate("returnDate")), d.getDouble("fine"),
                Transaction.Status.valueOf(d.getString("status")));
    }

    @Override
    public void add(Transaction t) throws LibraryException {
        try {
            txns.insertOne(toDocument(t));
        } catch (MongoException e) {
            throw new LibraryException("Could not save the transaction.", e);
        }
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(txns.find(eq("_id", id)).first()).map(this::fromDocument);
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> result = new ArrayList<>();
        for (Document d : txns.find()) {
            result.add(fromDocument(d));
        }
        return result;
    }

    /** Number of books a member currently has out. */
    public long countActiveByMember(String memberId) {
        return txns.countDocuments(and(eq("memberId", memberId), eq("status", Transaction.Status.ISSUED.name())));
    }

    /** True if the book is still ISSUED to someone. */
    public long countActiveByBook(String isbn) {
        return txns.countDocuments(and(eq("isbn", isbn), eq("status", Transaction.Status.ISSUED.name())));
    }

    @Override
    public void update(Transaction t) throws LibraryException {
        try {
            txns.replaceOne(eq("_id", t.getId()), toDocument(t));
        } catch (MongoException e) {
            throw new LibraryException("Could not update the transaction.", e);
        }
    }

    @Override
    public void delete(String id) throws LibraryException {
        try {
            txns.deleteOne(eq("_id", id));
        } catch (MongoException e) {
            throw new LibraryException("Could not delete the transaction.", e);
        }
    }
}
