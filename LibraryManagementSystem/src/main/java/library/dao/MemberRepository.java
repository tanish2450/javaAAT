package library.dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import library.db.MongoConnection;
import library.exception.LibraryException;
import library.model.Member;
import library.model.MemberType;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MemberRepository implements Repository<Member, String> {
    private final MongoCollection<Document> members = MongoConnection.getInstance().collection("members");

    private Document toDocument(Member m) {
        return new Document("_id", m.getId())
                .append("name", m.getName())
                .append("email", m.getEmail())
                .append("type", m.getType().name());
    }

    private Member fromDocument(Document d) {
        return new Member(d.getString("_id"), d.getString("name"), d.getString("email"),
                MemberType.valueOf(d.getString("type")));
    }

    @Override
    public void add(Member member) throws LibraryException {
        if (findById(member.getId()).isPresent()) {
            throw new LibraryException("A member with ID " + member.getId() + " already exists.");
        }
        try {
            members.insertOne(toDocument(member));
        } catch (MongoException e) {
            throw new LibraryException("Could not save the member.", e);
        }
    }

    @Override
    public Optional<Member> findById(String id) {
        Document d = members.find(eq("_id", id)).first();
        return Optional.ofNullable(d).map(this::fromDocument);
    }

    @Override
    public List<Member> findAll() {
        List<Member> result = new ArrayList<>();
        for (Document d : members.find()) {
            result.add(fromDocument(d));
        }
        return result;
    }

    @Override
    public void update(Member member) throws LibraryException {
        try {
            members.replaceOne(eq("_id", member.getId()), toDocument(member));
        } catch (MongoException e) {
            throw new LibraryException("Could not update the member.", e);
        }
    }

    @Override
    public void delete(String id) throws LibraryException {
        try {
            members.deleteOne(eq("_id", id));
        } catch (MongoException e) {
            throw new LibraryException("Could not delete the member.", e);
        }
    }
}
