package library.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import library.exception.LibraryException;
import org.bson.Document;

/** Single shared MongoDB connection (Singleton). */
public final class MongoConnection {
    private static final String URI = "mongodb://localhost:27017/?serverSelectionTimeoutMS=3000";
    private static final String DB_NAME = "library_db";

    private static MongoConnection instance;
    private final MongoClient client;
    private final MongoDatabase database;

    private MongoConnection() {
        client = MongoClients.create(URI);
        database = client.getDatabase(DB_NAME);
    }

    public static synchronized MongoConnection getInstance() {
        if (instance == null) {
            instance = new MongoConnection();
        }
        return instance;
    }

    public MongoCollection<Document> collection(String name) {
        return database.getCollection(name);
    }

    /** Sends a ping so we fail early if MongoDB is not running. */
    public void checkConnection() throws LibraryException {
        try {
            database.runCommand(new Document("ping", 1));
        } catch (RuntimeException e) {
            throw new LibraryException("Cannot reach MongoDB at localhost:27017. Is the server running?", e);
        }
    }

    public void close() { client.close(); }
}
