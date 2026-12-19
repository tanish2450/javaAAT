package library.model;

public class Member extends Person {
    private MemberType type;

    public Member(String id, String name, String email, MemberType type) {
        super(id, name, email);
        this.type = type;
    }

    public MemberType getType() { return type; }
    public void setType(MemberType type) { this.type = type; }

    @Override
    public String getRole() { return type.name(); }
}
