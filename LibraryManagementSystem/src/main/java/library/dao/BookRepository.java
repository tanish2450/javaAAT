package library.dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import library.db.MongoConnection;
import library.exception.LibraryException;
import library.model.Book;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Filters.regex;
import static com.mongodb.client.model.Updates.inc;

public class BookRepository implements Repository<Book, String> {
    private final MongoCollection<Document> books = MongoConnection.getInstance().collection("books");

    private Document toDocument(Book b) {
        return new Document("_id", b.getId())
                .append("title", b.getTitle())
                .append("author", b.getAuthor())
                .append("category", b.getCategory())
                .append("totalCopies", b.getTotalCopies())
                .append("availableCopies", b.getAvailableCopies());
    }

    private Book fromDocument(Document d) {
        return new Book(d.getString("_id"), d.getString("title"), d.getString("author"),
                d.getString("category"), d.getInteger("totalCopies"), d.getInteger("availableCopies"));
    }

    @Override
    public void add(Book book) throws LibraryException {
        if (findById(book.getId()).isPresent()) {
            throw new LibraryException("A book with ISBN " + book.getId() + " already exists.");
        }
        try {
            books.insertOne(toDocument(book));
        } catch (MongoException e) {
            throw new LibraryException("Could not save the book.", e);
        }
    }

    @Override
    public Optional<Book> findById(String isbn) {
        Document d = books.find(eq("_id", isbn)).first();
        return Optional.ofNullable(d).map(this::fromDocument);
    }

    @Override
    public List<Book> findAll() {
        List<Book> result = new ArrayList<>();
        for (Document d : books.find()) {
            result.add(fromDocument(d));
        }
        return result;
    }

    /** Search by title or author. */
    public List<Book> search(String keyword) {
        String pattern = Pattern.quote(keyword);
        List<Book> result = new ArrayList<>();
        for (Document d : books.find(or(regex("title", pattern, "i"), regex("author", pattern, "i")))) {
            result.add(fromDocument(d));
        }
        return result;
    }

    /** Overloaded search: restrict to one field ("title", "author" or "category"). */
    public List<Book> search(String field, String keyword) {
        List<Book> result = new ArrayList<>();
        for (Document d : books.find(regex(field, Pattern.quote(keyword), "i"))) {
            result.add(fromDocument(d));
        }
        return result;
    }

    @Override
    public void update(Book book) throws LibraryException {
        try {
            books.replaceOne(eq("_id", book.getId()), toDocument(book));
        } catch (MongoException e) {
            throw new LibraryException("Could not update the book.", e);
        }
    }

    /** Atomically adds delta (+1 / -1) to the available copies. */
    public void adjustAvailable(String isbn, int delta) {
        books.updateOne(eq("_id", isbn), inc("availableCopies", delta));
    }

    @Override
    public void delete(String isbn) throws LibraryException {
        try {
            books.deleteOne(eq("_id", isbn));
        } catch (MongoException e) {
            throw new LibraryException("Could not delete the book.", e);
        }
    }
}
